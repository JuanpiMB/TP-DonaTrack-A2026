(() => {
  const INTERVALO = 2000;
  const INTERVALO_SI_FALLA = 10000;

  const aviso = document.getElementById('importacion_progreso');
  if (!aviso) {
    return;
  }

  const titulo = aviso.querySelector('[data-importacion-titulo]');
  const avance = aviso.querySelector('[data-importacion-avance]');
  const archivo = aviso.querySelector('[data-importacion-archivo]');
  const valor = aviso.querySelector('[data-importacion-valor]');
  const barra = aviso.querySelector('[data-importacion-barra]');
  const texto = aviso.querySelector('[data-importacion-texto]');
  const enlace = aviso.querySelector('[data-importacion-enlace]');

  let vioEnCurso = false;

  const plural = (cantidad, singular, varias) => `${cantidad} ${cantidad === 1 ? singular : varias}`;

  const mostrarAvance = (estado) => {
    archivo.textContent = estado.nombreArchivo || 'Archivo CSV';
    valor.textContent = estado.totalFilas > 0
        ? `${estado.procesados} de ${estado.totalFilas} filas · ${estado.porcentaje}%`
        : 'Contando filas…';
    barra.value = estado.porcentaje;
    texto.textContent = 'Podés seguir usando el panel mientras tanto.';
    aviso.hidden = false;
  };

  const mostrarFin = (estado) => {
    const errores = (estado.errores || []).length;
    const tipo = estado.estado === 'FALLIDA'
        ? 'banner_error'
        : (errores > 0 ? 'banner_advertencia' : 'banner_exito');

    aviso.classList.remove('banner_info');
    aviso.classList.add(tipo);
    avance.hidden = true;
    titulo.textContent = estado.estado === 'FALLIDA'
        ? `La importación de ${estado.nombreArchivo} no terminó`
        : `Terminó la importación de ${estado.nombreArchivo}`;
    texto.textContent = `${plural(estado.creados, 'creado', 'creados')}, `
        + `${plural(estado.actualizados, 'actualizado', 'actualizados')}`
        + (errores > 0 ? ` y ${plural(errores, 'fila con error', 'filas con error')}.` : '.');
    enlace.hidden = false;
    aviso.hidden = false;
  };

  const consultar = async () => {
    let estado;
    try {
      const respuesta = await fetch(aviso.dataset.estado, {headers: {Accept: 'application/json'}});
      if (respuesta.redirected || respuesta.status === 401 || respuesta.status === 403
          || respuesta.status === 204) {
        return;
      }
      if (!respuesta.ok) {
        setTimeout(consultar, INTERVALO_SI_FALLA);
        return;
      }
      estado = await respuesta.json();
    } catch (error) {
      setTimeout(consultar, INTERVALO_SI_FALLA);
      return;
    }

    if (estado.estado === 'EN_CURSO') {
      vioEnCurso = true;
      mostrarAvance(estado);
      setTimeout(consultar, INTERVALO);
      return;
    }

    if (vioEnCurso) {
      if (document.querySelector('[data-recargar-al-terminar-importacion]')) {
        window.location.reload();
        return;
      }
      mostrarFin(estado);
    }
  };

  consultar();
})();
