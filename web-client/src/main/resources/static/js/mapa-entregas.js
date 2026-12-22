(() => {
  const AMBA = [[-34.95, -58.85], [-34.35, -58.15]];
  const MAPA_BASE = 'https://tile.openstreetmap.org/{z}/{x}/{y}.png';
  const ATRIBUCION =
      '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>';

  const lienzo = document.getElementById('mapa');
  if (!lienzo || typeof L === 'undefined') {
    return;
  }

  const mapa = L.map(lienzo);
  mapa.fitBounds(AMBA);
  L.tileLayer(MAPA_BASE, {maxZoom: 19, attribution: ATRIBUCION}).addTo(mapa);

  const lista = document.querySelector('.donaciones__lista');
  const botones = Array.from(document.querySelectorAll('.entidad__boton'));
  const ladoALado = window.matchMedia('(min-width: 64em)');
  const sinAnimacion = window.matchMedia('(prefers-reduced-motion: reduce)');

  const mostrar = (boton) => {
    const entidad = boton.closest('.entidad');
    const comportamiento = sinAnimacion.matches ? 'auto' : 'smooth';
    if (ladoALado.matches) {
      lista.scrollTo({top: entidad.offsetTop, behavior: comportamiento});
    } else {
      entidad.scrollIntoView({block: 'start', behavior: comportamiento});
    }
  };

  botones.forEach((boton) => {
    const nombre = boton.querySelector('.entidad__nombre').textContent.trim();
    const posicion = [parseFloat(boton.dataset.latitud), parseFloat(boton.dataset.longitud)];
    const marcador = L.marker(posicion, {
      icon: L.divIcon({
        className: 'mapa-marcador-area',
        html: '<span class="mapa-marcador mapa-marcador--verde"></span>',
        iconSize: [48, 48],
      }),
    }).addTo(mapa);
    marcador.getElement().setAttribute('aria-label', nombre);
    marcador.bindTooltip(nombre, {direction: 'top', offset: [0, -14]});
    const detalle = boton.closest('details');

    const abrirDesdeElMapa = () => {
      if (detalle.open) mostrar(boton);
      else detalle.open = true;
    };
    marcador.on('click', abrirDesdeElMapa);
    marcador.on('keydown', (evento) => {
      const tecla = evento.originalEvent.key;
      if (tecla === 'Enter' || tecla === ' ') {
        evento.originalEvent.preventDefault();
        abrirDesdeElMapa();
      }
    });

    detalle.addEventListener('toggle', () => {
      marcador.getElement().classList.toggle('mapa-marcador-area--activo', detalle.open);
      marcador.setZIndexOffset(detalle.open ? 1000 : 0);
      if (detalle.open) mostrar(boton);
    });
  });
})();
