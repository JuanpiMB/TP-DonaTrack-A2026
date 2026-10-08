(() => {
  const lista = document.querySelector('[data-bienes]');
  const plantilla = document.getElementById('bien_plantilla');
  const botonAgregar = document.querySelector('[data-agregar-bien]');
  if (!lista || !plantilla || !botonAgregar) {
    return;
  }

  const subcategorias = [...plantilla.content.querySelectorAll('option[data-categoria]')]
    .map((opcion) => ({
      valor: opcion.value,
      texto: opcion.textContent.trim(),
      categoria: opcion.dataset.categoria,
    }));

  function filtrarSubcategorias(bien) {
    const categoria = bien.querySelector('[data-categoria-select]').value;
    const select = bien.querySelector('[data-subcategoria-select]');
    const elegida = select.value;

    const vacia = new Option(categoria ? 'Elegí una opción' : 'Elegí primero una categoría', '');
    select.replaceChildren(vacia);
    subcategorias
      .filter((subcategoria) => subcategoria.categoria === categoria)
      .forEach((subcategoria) => {
        select.add(new Option(subcategoria.texto, subcategoria.valor, false, subcategoria.valor === elegida));
      });
  }

  function renumerar() {
    const bienes = lista.querySelectorAll('[data-bien]');
    bienes.forEach((bien, i) => {
      bien.querySelectorAll('[name], [id], [for], [aria-describedby]').forEach((campo) => {
        ['name', 'id', 'for', 'aria-describedby'].forEach((atributo) => {
          const valor = campo.getAttribute(atributo);
          if (valor) {
            campo.setAttribute(atributo, valor
              .replace(/bienes\[[^\]]*\]/g, `bienes[${i}]`)
              .replace(/bien_[^_\s]+_/g, `bien_${i}_`));
          }
        });
      });
      bien.querySelector('legend').textContent = `Bien ${i + 1}`;
      bien.querySelector('[data-quitar-bien]').hidden = bienes.length === 1;
    });
  }

  lista.addEventListener('change', (evento) => {
    if (evento.target.matches('[data-categoria-select]')) {
      filtrarSubcategorias(evento.target.closest('[data-bien]'));
    }
  });

  lista.addEventListener('click', (evento) => {
    const quitar = evento.target.closest('[data-quitar-bien]');
    if (quitar) {
      quitar.closest('[data-bien]').remove();
      renumerar();
      botonAgregar.focus();
    }
  });

  botonAgregar.addEventListener('click', () => {
    const nuevo = plantilla.content.firstElementChild.cloneNode(true);
    lista.append(nuevo);
    renumerar();
    filtrarSubcategorias(nuevo);
    nuevo.querySelector('input').focus();
  });

  botonAgregar.hidden = false;
  lista.querySelectorAll('[data-bien]').forEach(filtrarSubcategorias);
  renumerar();
})();
