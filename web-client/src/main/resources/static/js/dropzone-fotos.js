document.addEventListener("DOMContentLoaded", function () {
  var MAX_ARCHIVOS = 5;

  document.querySelectorAll(".campo_archivo_dropzone").forEach(function (zona) {
    var input = zona.querySelector(".campo_archivo_dropzone_control");
    if (!input) {
      return;
    }

    var contenedorPadre = zona.closest(".campo_archivo");
    var contenedorPrevisualizaciones = contenedorPadre
      ? contenedorPadre.querySelector(".campo_archivo_previsualizaciones")
      : null;

    var archivosActuales = new DataTransfer();

    zona.addEventListener("dragenter", function (e) {
      e.preventDefault();
      zona.classList.add("campo_archivo_dropzone_activo");
    });

    zona.addEventListener("dragover", function (e) {
      e.preventDefault();
      zona.classList.add("campo_archivo_dropzone_activo");
    });

    zona.addEventListener("dragleave", function (e) {
      e.preventDefault();
      zona.classList.remove("campo_archivo_dropzone_activo");
    });

    zona.addEventListener("drop", function (e) {
      e.preventDefault();
      zona.classList.remove("campo_archivo_dropzone_activo");
      if (e.dataTransfer && e.dataTransfer.files) {
        agregarArchivos(e.dataTransfer.files);
      }
    });

    input.addEventListener("change", function () {
      if (input.files) {
        agregarArchivos(input.files);
      }
    });

    function agregarArchivos(archivos) {
      for (var i = 0; i < archivos.length; i++) {
        if (archivosActuales.items.length >= MAX_ARCHIVOS) {
          break;
        }
        var archivo = archivos[i];
        if (!archivo.type.match(/^image\/(jpeg|png|webp)$/i)) {
          continue;
        }
        archivosActuales.items.add(archivo);
      }
      input.files = archivosActuales.files;
      renderizarPrevisualizaciones();
    }

    function renderizarPrevisualizaciones() {
      if (!contenedorPrevisualizaciones) {
        return;
      }
      contenedorPrevisualizaciones.innerHTML = "";

      for (var i = 0; i < archivosActuales.files.length; i++) {
        (function (indice) {
          var archivo = archivosActuales.files[indice];
          var div = document.createElement("div");
          div.className = "campo_archivo_previsualizacion";

          var img = document.createElement("img");
          img.alt = archivo.name;
          img.src = URL.createObjectURL(archivo);
          img.addEventListener("load", function () {
            URL.revokeObjectURL(img.src);
          });

          var botonQuitar = document.createElement("button");
          botonQuitar.type = "button";
          botonQuitar.className = "campo_archivo_previsualizacion_quitar";
          botonQuitar.setAttribute("aria-label", "Quitar " + archivo.name);
          botonQuitar.textContent = "✕";

          botonQuitar.addEventListener("click", function (e) {
            e.stopPropagation();
            e.preventDefault();
            var dt = new DataTransfer();
            for (var j = 0; j < archivosActuales.files.length; j++) {
              if (j !== indice) {
                dt.items.add(archivosActuales.files[j]);
              }
            }
            archivosActuales = dt;
            input.files = archivosActuales.files;
            renderizarPrevisualizaciones();
          });

          div.appendChild(img);
          div.appendChild(botonQuitar);
          contenedorPrevisualizaciones.appendChild(div);
        })(i);
      }
    }
  });
});
