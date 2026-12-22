(() => {
  const AMBA = [[-34.95, -58.85], [-34.35, -58.15]];
  const MAPA_BASE = 'https://tile.openstreetmap.org/{z}/{x}/{y}.png';
  const ATRIBUCION =
      '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>';
  const ENCUADRE = {padding: [48, 48], maxZoom: 15, animate: false};

  const lienzo = document.getElementById('seguimiento_mapa');
  if (!lienzo || typeof L === 'undefined') {
    return;
  }
  const INTERVALO = Number(lienzo.dataset.intervalo) || 5000;

  const mapa = L.map(lienzo);
  mapa.fitBounds(AMBA);
  L.tileLayer(MAPA_BASE, {maxZoom: 19, attribution: ATRIBUCION}).addTo(mapa);

  const datos = document.getElementById('seguimiento_datos');
  if (!datos) {
    return;
  }

  const inicial = JSON.parse(datos.textContent);
  const firma = (estado) => (estado.entregas || []).join(',');
  const firmaInicial = firma(inicial);
  const consulta = document.getElementById('seguimiento_consulta');
  const camiones = new Map();

  const icono = (nombre, ancla, alturaPopup) => L.icon({
    iconUrl: `${lienzo.dataset.iconos}/${nombre}.svg`,
    iconSize: [48, 48],
    iconAnchor: ancla,
    popupAnchor: [0, -alturaPopup],
  });
  const ICONO_CAMION = icono('camion', [24, 24], 18);
  const ICONO_ENTIDAD = icono('entidad', [24, 45], 40);
  const ICONO_DEPOSITO = icono('deposito', [24, 45], 40);

  const popup = (titulo, ...lineas) => {
    const contenido = document.createElement('div');
    const encabezado = document.createElement('strong');
    encabezado.textContent = titulo;
    contenido.append(encabezado);
    lineas.filter(Boolean).forEach((linea) => {
      const parrafo = document.createElement('p');
      parrafo.textContent = linea;
      contenido.append(parrafo);
    });
    return contenido;
  };

  const nombreCamion = (camion) =>
      camion.patente ? `Camión ${camion.patente}` : 'Sin datos del camión';

  const popupCamion = (camion) => popup(nombreCamion(camion),
      camion.actualizadoA ? `Actualizado a las ${camion.actualizadoA}` : null,
      camion.bienes && camion.bienes.length ? `Lleva: ${camion.bienes.join(', ')}` : null);

  const lugar = (datosLugar, icon) => {
    if (!datosLugar) {
      return;
    }
    L.marker([datosLugar.latitud, datosLugar.longitud], {alt: datosLugar.nombre, icon})
        .bindPopup(popup(datosLugar.nombre, datosLugar.direccion))
        .addTo(mapa);
  };

  const dibujarCamion = (camion) => {
    const posicion = [camion.latitud, camion.longitud];
    const existente = camiones.get(camion.idCamion);
    if (existente) {
      existente.setLatLng(posicion).setPopupContent(popupCamion(camion));
      return;
    }
    const marcador = L.marker(posicion, {
      alt: nombreCamion(camion),
      icon: ICONO_CAMION,
      zIndexOffset: 1000,
    })
        .bindPopup(popupCamion(camion))
        .addTo(mapa);
    camiones.set(camion.idCamion, marcador);
  };

  const encuadrar = () => {
    const puntos = [];
    mapa.eachLayer((capa) => {
      if (capa instanceof L.Marker) {
        puntos.push(capa.getLatLng());
      }
    });
    if (puntos.length) {
      mapa.fitBounds(L.latLngBounds(puntos), ENCUADRE);
    }
  };

  const actualizarTarjetas = (camion) => {
    if (!camion.actualizadoA) {
      return;
    }
    document.querySelectorAll('.card_donacion_fecha').forEach((fecha) => {
      if (fecha.dataset.camion === camion.idCamion) {
        fecha.textContent = `Actualizada a las ${camion.actualizadoA}`;
      }
    });
  };

  const horaActual = () => {
    const ahora = new Date();
    const dos = (numero) => String(numero).padStart(2, '0');
    return `${dos(ahora.getHours())}:${dos(ahora.getMinutes())}`;
  };

  const actualizar = async () => {
    try {
      const respuesta = await fetch(lienzo.dataset.posiciones, {
        headers: {Accept: 'application/json'},
      });
      if (respuesta.redirected) {
        window.location.href = respuesta.url;
        return;
      }
      if (respuesta.status === 401 || respuesta.status === 403) {
        window.location.reload();
        return;
      }
      if (respuesta.ok) {
        const estado = await respuesta.json();
        if (firma(estado) !== firmaInicial) {
          window.location.reload();
          return;
        }
        (estado.camiones || []).forEach((camion) => {
          dibujarCamion(camion);
          actualizarTarjetas(camion);
        });
      }
    } catch (error) {
      return;
    } finally {
      if (consulta) {
        consulta.textContent = horaActual();
      }
    }
  };

  const programar = () => {
    window.setTimeout(async () => {
      await actualizar();
      programar();
    }, INTERVALO);
  };

  lugar(inicial.deposito, ICONO_DEPOSITO);
  (inicial.destinos || []).forEach((destino) => lugar(destino, ICONO_ENTIDAD));
  (inicial.camiones || []).forEach(dibujarCamion);
  encuadrar();
  programar();
})();
