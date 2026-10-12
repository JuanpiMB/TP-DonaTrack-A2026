(() => {
  const movimientoReducido = window.matchMedia('(prefers-reduced-motion: reduce)');

  document.querySelectorAll('[data-carrusel]').forEach((carrusel) => {
    const pista = carrusel.querySelector('.galeria_fotos_carrusel_pista');
    const anterior = carrusel.querySelector('.galeria_fotos_carrusel_anterior');
    const siguiente = carrusel.querySelector('.galeria_fotos_carrusel_siguiente');
    const contador = carrusel.querySelector('.galeria_fotos_carrusel_contador');
    const anuncio = carrusel.querySelector('[data-anuncio]');
    const total = pista.children.length;
    let actual = 0;

    const mostrar = (indice, anunciar) => {
      const enfocada = document.activeElement;
      actual = indice;
      anterior.hidden = indice === 0;
      siguiente.hidden = indice === total - 1;
      if (enfocada === anterior && anterior.hidden) {
        siguiente.focus();
      }
      if (enfocada === siguiente && siguiente.hidden) {
        anterior.focus();
      }
      contador.textContent = `${indice + 1} / ${total}`;
      if (anunciar) {
        anuncio.textContent = `Foto ${indice + 1} de ${total}`;
      }
    };

    const ir = (paso) => {
      pista.scrollTo({
        left: (actual + paso) * pista.clientWidth,
        behavior: movimientoReducido.matches ? 'auto' : 'smooth',
      });
    };

    pista.addEventListener('scroll', () => {
      const indice = Math.round(pista.scrollLeft / pista.clientWidth);
      if (indice !== actual) {
        mostrar(indice, true);
      }
    }, {passive: true});
    anterior.addEventListener('click', () => ir(-1));
    siguiente.addEventListener('click', () => ir(1));

    contador.hidden = false;
    mostrar(0, false);
  });
})();
