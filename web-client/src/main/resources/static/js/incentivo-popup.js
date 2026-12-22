(() => {
    const CLAVE_VISTO = 'donatrack_popup_incentivo_visto';
    const ID_MODAL = 'modal-incentivo';
    const RETRASO_MS = 350;

    function iniciarPopupIncentivo() {
        const modal = document.getElementById(ID_MODAL);

        // 1. Si el modal no está en el DOM (ej. inició sesión un DONANTE_JURIDICO), salimos
        if (!modal) return;

        // 2. Si ya se mostró en esta sesión de pestaña, no volvemos a abrirlo
        if (sessionStorage.getItem(CLAVE_VISTO) === 'true') return;

        // 3. Si la URL ya tiene otro #ancla abierto, no lo pisamos
        if (window.location.hash && window.location.hash !== `#${ID_MODAL}`) return;

        // 4. Esperamos 350 ms para que termine de renderizar el tablero y abrimos el modal
        window.setTimeout(() => {
            window.location.hash = ID_MODAL;
            sessionStorage.setItem(CLAVE_VISTO, 'true');
        }, RETRASO_MS);
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', iniciarPopupIncentivo);
    } else {
        iniciarPopupIncentivo();
    }
})();