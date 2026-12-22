(() => {
  const MAPA_BASE = 'https://tile.openstreetmap.org/{z}/{x}/{y}.png';
  const ATRIBUCION =
      '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>';

  const lienzo = document.getElementById('recorrido_mapa');
  if (!lienzo || typeof L === 'undefined') {
    return;
  }

  const datos = lienzo.dataset;
  const destino = [Number(datos.latitud), Number(datos.longitud)];
  const origen = [Number(datos.depositoLatitud), Number(datos.depositoLongitud)];
  if ([...destino, ...origen].some(Number.isNaN)) {
    return;
  }

  const mapa = L.map(lienzo, {scrollWheelZoom: false});
  const encuadrar = () => mapa.fitBounds(L.latLngBounds([origen, destino]), {padding: [48, 48], maxZoom: 15, animate: false});
  encuadrar();
  if ('ResizeObserver' in window) {
    new ResizeObserver(() => {
      mapa.invalidateSize();
      encuadrar();
    }).observe(lienzo);
  }
  L.tileLayer(MAPA_BASE, {maxZoom: 19, attribution: ATRIBUCION}).addTo(mapa);

  const icono = (nombre) => L.icon({
    iconUrl: `${datos.iconos}/${nombre}.svg`,
    iconSize: [48, 48],
    iconAnchor: [24, 45],
    popupAnchor: [0, -40],
  });

  const popup = (titulo, linea) => {
    const contenido = document.createElement('div');
    const encabezado = document.createElement('strong');
    encabezado.textContent = titulo;
    contenido.append(encabezado);
    if (linea) {
      const parrafo = document.createElement('p');
      parrafo.textContent = linea;
      contenido.append(parrafo);
    }
    return contenido;
  };

  // Curva suave entre los dos puntos: se lee como "trayecto" y no como una frontera
  const curva = (a, b, pasos = 40) => {
    const medio = [(a[0] + b[0]) / 2, (a[1] + b[1]) / 2];
    const dx = b[1] - a[1];
    const dy = b[0] - a[0];
    const control = [medio[0] + dx * 0.25, medio[1] - dy * 0.25];
    return Array.from({length: pasos + 1}, (_, i) => {
      const t = i / pasos;
      const u = 1 - t;
      return [
        u * u * a[0] + 2 * u * t * control[0] + t * t * b[0],
        u * u * a[1] + 2 * u * t * control[1] + t * t * b[1],
      ];
    });
  };

  L.polyline(curva(origen, destino), {
    color: '#17784A',
    weight: 4,
    opacity: 0.85,
    dashArray: '2 10',
    lineCap: 'round',
    className: 'recorrido_donacion_trazo',
  }).addTo(mapa);

  L.marker(origen, {icon: icono('deposito'), title: 'Depósito de Av. Medrano 951', alt: 'Depósito'})
      .addTo(mapa)
      .bindPopup(popup('Depósito', 'Av. Medrano 951, CABA'));

  const marcadorEntidad = L.marker(destino, {icon: icono('entidad'), title: datos.entidad, alt: datos.entidad})
      .addTo(mapa)
      .bindPopup(popup(datos.entidad, datos.direccion), {autoPan: false});
  if (lienzo.clientWidth >= 480) {
    marcadorEntidad.openPopup();
  }
})();
