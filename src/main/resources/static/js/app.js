// Confirmación con modal de Bootstrap para formularios con el atributo data-confirmar.
document.addEventListener('DOMContentLoaded', function () {
    var modalElemento = document.getElementById('modalConfirmar');
    if (!modalElemento || typeof bootstrap === 'undefined') {
        return;
    }
    var modal = new bootstrap.Modal(modalElemento);
    var mensaje = document.getElementById('modalConfirmarMensaje');
    var aceptar = document.getElementById('modalConfirmarAceptar');
    var formularioPendiente = null;

    document.querySelectorAll('form[data-confirmar]').forEach(function (formulario) {
        formulario.addEventListener('submit', function (evento) {
            evento.preventDefault();
            formularioPendiente = formulario;
            mensaje.textContent = formulario.getAttribute('data-confirmar');
            modal.show();
        });
    });

    aceptar.addEventListener('click', function () {
        if (formularioPendiente) {
            aceptar.disabled = true;
            formularioPendiente.submit();
        }
    });

    modalElemento.addEventListener('hidden.bs.modal', function () {
        aceptar.disabled = false;
    });

    // Calcula el total en la pantalla de reserva.
    var cantidad = document.getElementById('cantidad');
    var total = document.getElementById('totalReserva');
    if (cantidad && total) {
        var precio = parseFloat(total.getAttribute('data-precio')) || 0;
        var formato = new Intl.NumberFormat('es-CR', { style: 'currency', currency: 'CRC' });
        var actualizar = function () {
            var n = parseInt(cantidad.value, 10);
            total.textContent = n > 0 ? formato.format(precio * n) : '—';
        };
        cantidad.addEventListener('input', actualizar);
        actualizar();
    }
});
