
document.addEventListener('DOMContentLoaded', function () {
    const confirmModal = document.getElementById('confirmModal');
    if (confirmModal) { 
        confirmModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            document.getElementById('modalId').value = button.getAttribute('data-bs-id');
            document.getElementById('modalDescripcion').textContent = button.getAttribute('data-bs-descripcion');
        });
    }
});


setTimeout(() => {
    document.querySelectorAll('.toast').forEach(t => t.classList.remove('show'));
}, 4000);

//Solo el rol CLIENTE pide elegir un cliente al registrar un usuario
document.addEventListener('DOMContentLoaded', function () {
    const rol = document.getElementById('idRol');
    const bloque = document.getElementById('bloque-cliente');
    const cliente = document.getElementById('idCliente');
    if (!rol || !bloque || !cliente) {
        return;
    }
    function mostrarCliente() {
        const esCliente = rol.options[rol.selectedIndex].dataset.rol === 'CLIENTE';
        bloque.hidden = !esCliente;
        cliente.disabled = !esCliente;
        cliente.required = esCliente;
    }
    rol.addEventListener('change', mostrarCliente);
    mostrarCliente();
});
