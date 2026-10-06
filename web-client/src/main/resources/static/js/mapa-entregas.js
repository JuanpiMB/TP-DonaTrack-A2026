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
  const marcadores = new Map();
  const ladoALado = window.matchMedia('(min-width: 64em)');
  const sinAnimacion = window.matchMedia('(prefers-reduced-motion: reduce)');

  const elegir = (idElegido) => {
    botones.forEach((boton) => {
      const id = boton.getAttribute('aria-controls');
      const abierta = id === idElegido;
      boton.setAttribute('aria-expanded', String(abierta));
      document.getElementById(id).hidden = !abierta;
      const marcador = marcadores.get(id);
      marcador.getElement().classList.toggle('mapa-marcador-area--activo', abierta);
      marcador.setZIndexOffset(abierta ? 1000 : 0);
    });
  };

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
    const id = boton.getAttribute('aria-controls');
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
    marcadores.set(id, marcador);

    const abrirDesdeElMapa = () => {
      elegir(id);
      mostrar(boton);
    };
    marcador.on('click', abrirDesdeElMapa);
    marcador.on('keydown', (evento) => {
      const tecla = evento.originalEvent.key;
      if (tecla === 'Enter' || tecla === ' ') {
        evento.originalEvent.preventDefault();
        abrirDesdeElMapa();
      }
    });

    boton.addEventListener('click', () => {
      if (boton.getAttribute('aria-expanded') === 'true') {
        elegir(null);
        return;
      }
      elegir(id);
      mostrar(boton);
    });
  });
})();
