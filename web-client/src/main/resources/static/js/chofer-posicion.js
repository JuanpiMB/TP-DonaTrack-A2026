(() => {
  const INTERVALO_GPS = 5000;
  const PASO_SIMULACION = 3000;
  const PASOS_POR_TRAMO = 15;
  const VELOCIDAD_SIMULADA_KMH = 35;

  document.querySelectorAll('.recorrido_posicion').forEach((panel) => {
    const tarjeta = panel.closest('.camion_tarjeta');
    const estado = panel.querySelector('[data-estado-posicion]');
    const botonGps = panel.querySelector('[data-compartir]');
    const botonSimular = panel.querySelector('[data-simular]');
    let seguimientoGps = null;
    let simulacion = null;
    let ultimoEnvio = 0;

    const hora = () => new Date().toLocaleTimeString('es-AR');

    // Devuelve false cuando no tiene sentido seguir mandando (el recorrido ya no está en curso)
    const enviar = async (latitud, longitud, velocidadKmh) => {
      try {
        const respuesta = await fetch(panel.dataset.posicion, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            [panel.dataset.csrfHeader]: panel.dataset.csrf,
          },
          body: JSON.stringify({latitud, longitud, velocidadKmh}),
        });
        if (respuesta.redirected) {
          window.location.href = respuesta.url;
          return false;
        }
        if (respuesta.status === 400 || respuesta.status === 403) {
          estado.textContent = 'Este recorrido ya no está en curso. Recargá la página.';
          return false;
        }
        if (!respuesta.ok) {
          estado.textContent = 'No pudimos mandar tu ubicación. Reintentamos en unos segundos.';
          return true;
        }
        estado.textContent = `Ubicación enviada a las ${hora()}`;
        return true;
      } catch (error) {
        estado.textContent = 'Sin conexión. Reintentamos en unos segundos.';
        return true;
      }
    };

    const detenerGps = () => {
      if (seguimientoGps !== null) {
        navigator.geolocation.clearWatch(seguimientoGps);
      }
      seguimientoGps = null;
      botonGps.textContent = 'Compartir mi ubicación';
    };

    const detenerSimulacion = () => {
      if (simulacion !== null) {
        window.clearTimeout(simulacion);
      }
      simulacion = null;
      botonSimular.textContent = 'Simular recorrido';
    };

    // Depósito y paradas que tienen coordenadas, en el orden del recorrido
    const puntos = () => {
      const lista = [];
      const desde = [parseFloat(panel.dataset.depositoLatitud), parseFloat(panel.dataset.depositoLongitud)];
      if (!desde.some(Number.isNaN)) {
        lista.push(desde);
      }
      tarjeta.querySelectorAll('.recorrido_parada').forEach((parada) => {
        const punto = [parseFloat(parada.dataset.latitud), parseFloat(parada.dataset.longitud)];
        if (!punto.some(Number.isNaN)) {
          lista.push(punto);
        }
      });
      return lista;
    };

    // Línea recta entre cada par de puntos, partida en pasos iguales
    const trayecto = (lista) => {
      const camino = [];
      for (let i = 0; i < lista.length - 1; i++) {
        const [desde, hasta] = [lista[i], lista[i + 1]];
        for (let paso = 0; paso < PASOS_POR_TRAMO; paso++) {
          const avance = paso / PASOS_POR_TRAMO;
          camino.push([
            desde[0] + (hasta[0] - desde[0]) * avance,
            desde[1] + (hasta[1] - desde[1]) * avance,
          ]);
        }
      }
      camino.push(lista[lista.length - 1]);
      return camino;
    };

    botonGps.addEventListener('click', () => {
      if (seguimientoGps !== null) {
        detenerGps();
        estado.textContent = 'Dejaste de compartir tu ubicación.';
        return;
      }
      if (!('geolocation' in navigator)) {
        estado.textContent = 'Este navegador no puede dar tu ubicación.';
        return;
      }
      detenerSimulacion();
      estado.textContent = 'Buscando tu ubicación…';
      botonGps.textContent = 'Dejar de compartir';
      seguimientoGps = navigator.geolocation.watchPosition(
          async (posicion) => {
            const ahora = Date.now();
            if (ahora - ultimoEnvio < INTERVALO_GPS) {
              return;
            }
            ultimoEnvio = ahora;
            const velocidad = posicion.coords.speed ? posicion.coords.speed * 3.6 : 0;
            if (!await enviar(posicion.coords.latitude, posicion.coords.longitude, velocidad)) {
              detenerGps();
            }
          },
          (error) => {
            estado.textContent = error.code === error.PERMISSION_DENIED
                ? 'No diste permiso para usar tu ubicación.'
                : 'No pudimos obtener tu ubicación.';
            detenerGps();
          },
          {enableHighAccuracy: true, maximumAge: 0, timeout: 20000});
    });

    botonSimular.addEventListener('click', () => {
      if (simulacion !== null) {
        detenerSimulacion();
        estado.textContent = 'Simulación detenida.';
        return;
      }
      const lista = puntos();
      if (lista.length < 2) {
        estado.textContent = 'Faltan las coordenadas del depósito o de las paradas para simular.';
        return;
      }
      detenerGps();
      const camino = trayecto(lista);
      let indice = 0;
      botonSimular.textContent = 'Detener simulación';

      const avanzar = async () => {
        const [latitud, longitud] = camino[indice];
        const ultimo = indice === camino.length - 1;
        const seguir = await enviar(latitud, longitud, ultimo ? 0 : VELOCIDAD_SIMULADA_KMH);
        if (simulacion === null) {
          return;
        }
        indice++;
        if (!seguir || indice >= camino.length) {
          detenerSimulacion();
          if (seguir) {
            estado.textContent = `Llegaste a la última parada (${hora()}).`;
          }
          return;
        }
        simulacion = window.setTimeout(avanzar, PASO_SIMULACION);
      };
      simulacion = 0;
      avanzar();
    });
  });
})();
