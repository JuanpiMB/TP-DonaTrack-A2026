(() => {
  'use strict';

  const hero = document.querySelector('.heroe');
  const viaje = document.querySelector('.viaje');
  const escena = viaje.querySelector('.viaje-escena');
  const ruta = escena.querySelector('#ruta-ilustrada');
  const trazo = escena.querySelector('.viaje-trazo');
  const paquete = escena.querySelector('.viaje-paquete');
  const paradas = [...escena.querySelectorAll('.viaje-paradas circle')];
  const etapas = [...viaje.querySelectorAll('.viaje-etapas li')];
  const lectura = escena.querySelector('.viaje-lectura');
  const reducir = matchMedia('(prefers-reduced-motion: reduce)');
  const longitud = ruta.getTotalLength();

  // El camino avanza siempre hacia la derecha. Ubicar cada parada una sola vez.
  const distancias = paradas.map((parada) => {
    const x = parada.cx.baseVal.value;
    let inicio = 0;
    let fin = longitud;
    for (let i = 0; i < 15; i++) {
      const medio = (inicio + fin) / 2;
      if (ruta.getPointAtLength(medio).x < x) inicio = medio;
      else fin = medio;
    }
    return (inicio + fin) / 2;
  });
  distancias[0] = 0;
  distancias[distancias.length - 1] = longitud;
  trazo.setAttribute('d', ruta.getAttribute('d'));
  trazo.style.strokeDasharray = String(longitud);

  let centros = [];
  let lineaLectura = 0;
  let finHero = 0;
  let fotograma = 0;
  let activa = -1;
  let ultimoAvance = -1;

  function medir() {
    const y = window.scrollY;
    centros = etapas.map((etapa) => {
      const rect = etapa.getBoundingClientRect();
      return y + rect.top + rect.height / 2;
    });
    finHero = y + hero.getBoundingClientRect().bottom;
    lineaLectura = window.innerHeight * .54;
    if (matchMedia('(max-width: 700px)').matches) {
      lineaLectura = Math.max(lineaLectura, escena.offsetHeight + 70);
    }
    solicitar();
  }

  function dibujar() {
    fotograma = 0;
    if (reducir.matches) return;
    const y = window.scrollY;
    if (y <= finHero + 100) hero.style.setProperty('--profundidad', Math.min(16, y * .045) + 'px');
    const posicion = y + lineaLectura;
    let i = 0;
    while (i < centros.length - 2 && posicion > centros[i + 1]) i++;
    const fraccion = Math.max(0, Math.min(1, (posicion - centros[i]) / (centros[i + 1] - centros[i])));
    const avance = distancias[i] + fraccion * (distancias[i + 1] - distancias[i]);
    if (avance === ultimoAvance) return;
    ultimoAvance = avance;
    const punto = ruta.getPointAtLength(avance);
    paquete.setAttribute('transform', 'translate(' + punto.x + ' ' + punto.y + ')');
    trazo.style.strokeDashoffset = String(longitud - avance);
    const indice = i + Math.round(fraccion);
    if (indice === activa) return;
    if (activa >= 0) etapas[activa].classList.remove('actual');
    etapas[indice].classList.add('actual');
    lectura.textContent = 'Etapa ' + (indice + 1) + ' de ' + etapas.length;
    activa = indice;
  }

  function solicitar() {
    if (!fotograma && !reducir.matches) fotograma = requestAnimationFrame(dibujar);
  }

  function configurar() {
    viaje.classList.toggle('en-movimiento', !reducir.matches);
    lectura.hidden = reducir.matches;
    if (reducir.matches) {
      window.removeEventListener('scroll', solicitar);
      hero.style.removeProperty('--profundidad');
      if (activa >= 0) etapas[activa].classList.remove('actual');
      activa = -1;
      ultimoAvance = -1;
      trazo.style.strokeDashoffset = '0';
      paquete.setAttribute('transform', 'translate(' + paradas.at(-1).cx.baseVal.value + ' ' + paradas.at(-1).cy.baseVal.value + ')');
      return;
    }
    window.addEventListener('scroll', solicitar, {passive: true});
    medir();
  }

  reducir.addEventListener('change', configurar);
  window.addEventListener('resize', medir);
  if ('ResizeObserver' in window) {
    const cambios = new ResizeObserver(medir);
    cambios.observe(hero);
    cambios.observe(viaje);
  }
  configurar();
})();
