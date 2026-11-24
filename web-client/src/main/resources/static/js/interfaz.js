(() => {
  'use strict';

  const ENFOCABLES = 'a[href], button:not([disabled]), input:not([type="hidden"]):not([disabled]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])';

  function confirmar({ titulo, mensaje, aceptar }) {
    return new Promise((resolver) => {
      const dialogo = document.createElement('dialog');
      dialogo.className = 'dialogo';
      dialogo.setAttribute('aria-labelledby', 'dialogo_titulo');
      dialogo.setAttribute('aria-describedby', 'dialogo_texto');
      dialogo.innerHTML = `
        <form method="dialog" class="dialogo_cuerpo">
          <h2 class="modal_titulo" id="dialogo_titulo"></h2>
          <p class="modal_texto" id="dialogo_texto"></p>
          <div class="modal_acciones">
            <button class="boton boton_secundario" value="cancelar">Cancelar</button>
            <button class="boton boton_primario admin_boton_peligro_solido" value="aceptar"></button>
          </div>
        </form>`;
      dialogo.querySelector('#dialogo_titulo').textContent = titulo;
      dialogo.querySelector('#dialogo_texto').textContent = mensaje;
      dialogo.querySelector('[value="aceptar"]').textContent = aceptar;
      document.body.append(dialogo);
      dialogo.addEventListener('close', () => {
        resolver(dialogo.returnValue === 'aceptar');
        dialogo.remove();
      });
      dialogo.showModal();
      dialogo.querySelector('[value="cancelar"]').focus();
    });
  }

  function marcarEnviando(formulario, boton) {
    formulario.dataset.enviando = 'true';
    if (!boton) return;
    boton.setAttribute('aria-busy', 'true');
    boton.classList.add('boton_cargando');
    setTimeout(() => { boton.disabled = true; }, 0);
    setTimeout(() => restaurar(formulario), 15000);
  }

  function restaurar(formulario) {
    delete formulario.dataset.enviando;
    formulario.querySelectorAll('.boton_cargando').forEach((boton) => {
      boton.disabled = false;
      boton.removeAttribute('aria-busy');
      boton.classList.remove('boton_cargando');
    });
  }

  document.addEventListener('submit', async (evento) => {
    const formulario = evento.target;
    if (!(formulario instanceof HTMLFormElement) || evento.defaultPrevented) return;
    if (formulario.method.toLowerCase() === 'dialog') return;

    const boton = evento.submitter;

    if (formulario.dataset.enviando) {
      evento.preventDefault();
      return;
    }

    if (formulario.dataset.confirmar && !formulario.dataset.confirmado) {
      evento.preventDefault();
      const aceptado = await confirmar({
        titulo: formulario.dataset.confirmarTitulo || '¿Querés continuar?',
        mensaje: formulario.dataset.confirmar,
        aceptar: formulario.dataset.confirmarAceptar || 'Sí, continuar',
      });
      if (!aceptado) {
        boton?.focus();
        return;
      }
      formulario.dataset.confirmado = 'true';
      formulario.requestSubmit(boton || undefined);
      return;
    }

    if (formulario.method.toLowerCase() === 'get') return;
    marcarEnviando(formulario, boton);
  });

  window.addEventListener('pageshow', (evento) => {
    if (!evento.persisted) return;
    document.querySelectorAll('form[data-enviando]').forEach(restaurar);
    document.querySelectorAll('form[data-confirmado]').forEach((f) => delete f.dataset.confirmado);
  });

  let disparadorModal = null;

  function modalAbierto() {
    const id = decodeURIComponent(location.hash.slice(1));
    if (!id) return null;
    const elemento = document.getElementById(id);
    return elemento && elemento.classList.contains('modal_fondo') ? elemento : null;
  }

  function alCambiarModal() {
    const fondo = modalAbierto();
    if (!fondo) {
      disparadorModal?.focus();
      disparadorModal = null;
      return;
    }
    const caja = fondo.querySelector('.modal') || fondo;
    caja.setAttribute('aria-modal', 'true');
    if (!caja.hasAttribute('tabindex')) caja.setAttribute('tabindex', '-1');
    const conError = caja.querySelector('[aria-invalid="true"]');
    const primero = conError
      || caja.querySelector('input:not([type="hidden"]):not([disabled]), select, textarea')
      || caja.querySelector('.modal_acciones a[href], .modal_acciones button');
    (primero || caja).focus();
  }

  document.addEventListener('click', (evento) => {
    const enlace = evento.target.closest('a[href^="#modal"]');
    if (enlace) disparadorModal = enlace;
  });

  document.addEventListener('keydown', (evento) => {
    const fondo = modalAbierto();
    if (!fondo) return;
    if (evento.key === 'Escape') {
      const cancelar = fondo.querySelector('.modal_acciones a[href]');
      if (cancelar) cancelar.click();
      else history.back();
      return;
    }
    if (evento.key !== 'Tab') return;
    const enfocables = [...fondo.querySelectorAll(ENFOCABLES)].filter((el) => el.offsetParent !== null);
    if (!enfocables.length) return;
    const primero = enfocables[0];
    const ultimo = enfocables[enfocables.length - 1];
    if (evento.shiftKey && document.activeElement === primero) {
      evento.preventDefault();
      ultimo.focus();
    } else if (!evento.shiftKey && document.activeElement === ultimo) {
      evento.preventDefault();
      primero.focus();
    }
  });

  window.addEventListener('hashchange', alCambiarModal);

  function prepararClaves() {
    document.querySelectorAll('input[type="password"].campo_texto_control').forEach((campo) => {
      if (campo.dataset.revelable) return;
      campo.dataset.revelable = 'true';
      let envoltorio = campo.closest('.campo_texto_envoltorio');
      if (!envoltorio) {
        envoltorio = document.createElement('div');
        envoltorio.className = 'campo_texto_envoltorio';
        campo.before(envoltorio);
        envoltorio.append(campo);
      }
      const boton = document.createElement('button');
      boton.type = 'button';
      boton.className = 'campo_texto_revelar';
      boton.innerHTML = `
        <svg class="campo_texto_revelar_ojo campo_texto_revelar_abierto" viewBox="0 0 24 24" aria-hidden="true">
          <path d="M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12Z"/><circle cx="12" cy="12" r="3"/>
        </svg>
        <svg class="campo_texto_revelar_ojo campo_texto_revelar_cerrado" viewBox="0 0 24 24" aria-hidden="true">
          <path d="M2 10s3.6 5 10 5 10-5 10-5"/><path d="M4.6 12.9 3 15M9.2 14.6 8.6 17M14.8 14.6l.6 2.4M19.4 12.9 21 15"/>
        </svg>`;
      const actualizar = (visible) => {
        const texto = visible ? 'Ocultar contraseña' : 'Mostrar contraseña';
        boton.setAttribute('aria-label', texto);
        boton.title = texto;
        boton.setAttribute('aria-pressed', String(visible));
      };
      actualizar(false);
      if (campo.id) boton.setAttribute('aria-controls', campo.id);
      boton.addEventListener('click', () => {
        const visible = campo.type === 'password';
        campo.type = visible ? 'text' : 'password';
        actualizar(visible);
      });
      campo.classList.add('campo_texto_control_con_revelar');
      envoltorio.append(boton);
    });
  }

  function prepararContadores() {
    document.querySelectorAll('textarea[maxlength].campo_texto_control').forEach((campo) => {
      if (campo.dataset.contador) return;
      campo.dataset.contador = 'true';
      const maximo = Number(campo.getAttribute('maxlength'));
      const contador = document.createElement('p');
      contador.className = 'campo_texto_contador';
      contador.setAttribute('aria-hidden', 'true');
      const anuncio = document.createElement('p');
      anuncio.className = 'oculto_visual';
      anuncio.setAttribute('aria-live', 'polite');
      let espera;
      const actualizar = () => {
        const restantes = maximo - campo.value.length;
        const texto = restantes === 1 ? 'Te queda 1 carácter' : `Te quedan ${restantes} caracteres`;
        contador.textContent = texto;
        contador.classList.toggle('campo_texto_contador_limite', restantes <= Math.max(10, maximo * 0.1));
        clearTimeout(espera);
        espera = setTimeout(() => { anuncio.textContent = texto; }, 1000);
      };
      campo.addEventListener('input', actualizar);
      contador.textContent = `Hasta ${maximo} caracteres`;
      campo.after(contador, anuncio);
    });
  }

  function textoDeEtiqueta(campo) {
    const etiqueta = campo.id ? document.querySelector(`label[for="${CSS.escape(campo.id)}"]`) : null;
    if (!etiqueta) return campo.name || 'Campo';
    const copia = etiqueta.cloneNode(true);
    copia.querySelectorAll('.campo_texto_obligatorio, .campo_texto_opcional, [aria-hidden="true"]').forEach((n) => n.remove());
    return copia.textContent.replace(/\s+/g, ' ').trim();
  }

  function textoDeError(campo) {
    const ids = (campo.getAttribute('aria-describedby') || '').split(/\s+/).filter(Boolean);
    for (const id of ids) {
      const nodo = document.getElementById(id);
      if (nodo && nodo.classList.contains('mensaje_error') && nodo.textContent.trim()) {
        return nodo.textContent.replace(/\s+/g, ' ').trim();
      }
    }
    return '';
  }

  function prepararResumenErrores() {
    document.querySelectorAll('form').forEach((formulario) => {
      const invalidos = [...formulario.querySelectorAll('[aria-invalid="true"][id]')];
      if (!invalidos.length || formulario.querySelector('.resumen_errores')) return;

      const resumen = document.createElement('div');
      resumen.className = 'banner banner_error resumen_errores';
      resumen.setAttribute('role', 'alert');
      resumen.setAttribute('tabindex', '-1');
      const titulo = document.createElement('p');
      titulo.className = 'banner_titulo';
      titulo.textContent = invalidos.length === 1 ? 'Revisá este campo antes de seguir' : `Revisá estos ${invalidos.length} campos antes de seguir`;
      const lista = document.createElement('ul');
      lista.className = 'resumen_errores_lista';
      invalidos.forEach((campo) => {
        const item = document.createElement('li');
        const enlace = document.createElement('a');
        enlace.href = `#${campo.id}`;
        const error = textoDeError(campo);
        enlace.textContent = error ? `${textoDeEtiqueta(campo)}: ${error}` : textoDeEtiqueta(campo);
        enlace.addEventListener('click', (evento) => {
          evento.preventDefault();
          campo.focus();
          campo.scrollIntoView({ block: 'center' });
        });
        item.append(enlace);
        lista.append(item);
      });
      const contenido = document.createElement('div');
      contenido.className = 'banner_contenido';
      contenido.append(titulo, lista);
      resumen.append(contenido);
      formulario.prepend(resumen);
      if (!formulario.closest('.modal_fondo')) resumen.focus();
    });
  }

  function iniciar() {
    prepararClaves();
    prepararContadores();
    prepararResumenErrores();
    if (modalAbierto()) alCambiarModal();
  }

  window.addEventListener('load', () => {
    const fondo = modalAbierto();
    if (!fondo) return;
    const caja = fondo.querySelector('.modal') || fondo;
    const activo = document.activeElement;
    if (activo === fondo || activo === caja || !caja.contains(activo)) {
      requestAnimationFrame(alCambiarModal);
    }
  });

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', iniciar);
  } else {
    iniciar();
  }
})();
