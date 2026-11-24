(() => {
  'use strict';

  const header = document.querySelector('.header');
  const boton = header && header.querySelector('.header_menu');
  const nav = header && header.querySelector('.header_nav');
  if (!boton || !nav) return;

  header.classList.add('header--con-menu');
  boton.hidden = false;

  const abrir = (abierto) => {
    header.classList.toggle('header--abierto', abierto);
    boton.setAttribute('aria-expanded', String(abierto));
    boton.setAttribute('aria-label', abierto ? 'Cerrar el menú de secciones' : 'Abrir el menú de secciones');
  };

  boton.addEventListener('click', () => abrir(boton.getAttribute('aria-expanded') !== 'true'));
  nav.addEventListener('click', (evento) => {
    if (evento.target.closest('a')) abrir(false);
  });
  document.addEventListener('keydown', (evento) => {
    if (evento.key === 'Escape' && header.classList.contains('header--abierto')) {
      abrir(false);
      boton.focus();
    }
  });
  document.addEventListener('click', (evento) => {
    if (!header.contains(evento.target)) abrir(false);
  });
  matchMedia('(min-width: 769px)').addEventListener('change', () => abrir(false));
})();
