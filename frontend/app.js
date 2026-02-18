// ============================================================
// app.js: Logica completa del frontend de Infinite Craft.
// Se encarga de:
//   1. Comunicarse con el backend (API REST) via fetch
//   2. Gestionar el drag & drop de elementos
//   3. Renderizar la interfaz dinamicamente
//   4. Mostrar resultados y animaciones
// ============================================================

// URL base del backend. Todas las peticiones HTTP van a esta direccion.
// El backend corre en localhost:8080 y expone la API bajo /api.
const API_URL = 'http://localhost:8080/api';

// ID del usuario actual. Esta hardcodeado (fijo) para simplificar.
// En una app real, se obtendria tras un login. Este ID corresponde
// al nodo User con id=83 en la base de datos Neo4j.
const USER_ID = 83;

// ============================================================
// VARIABLES DE ESTADO GLOBAL
// ============================================================

// Array con los elementos disponibles del usuario (los que aparecen en la sidebar).
// Se carga desde el backend al iniciar la pagina.
let availableElements = [];

// Array con los elementos que el usuario ha descubierto.
// Se usa para el contador y para el modal de descubrimientos.
let discoveredElements = [];

// Referencia al elemento que se esta arrastrando actualmente.
// Se asigna en el evento dragstart y se usa en el evento drop.
let draggedElement = null;

// Referencias a los elementos colocados en cada slot de combinacion.
// Son null cuando el slot esta vacio, o un objeto {id, name, emoji} cuando tiene elemento.
let slot1Element = null;
let slot2Element = null;

// ============================================================
// INICIALIZACION: Se ejecuta cuando el HTML termina de cargarse
// ============================================================
// DOMContentLoaded se dispara cuando el navegador termina de parsear el HTML.
// Es el momento seguro para acceder a elementos del DOM (getElementById, etc.).
document.addEventListener('DOMContentLoaded', async () => {
    console.log('Iniciando Infinite Craft...');

    try {
        // Carga los elementos disponibles del usuario desde el backend
        await loadUserElements();
        // Carga los elementos descubiertos (para el contador)
        await loadDiscoveredElements();
        // Configura los eventos de drag & drop en los slots
        setupDragAndDrop();
        console.log('Juego inicializado');
    } catch (error) {
        console.error('Error:', error);
        // Si el backend no esta corriendo, se muestra una alerta
        alert('Error al conectar con el servidor. ¿Está corriendo el backend?');
    }
});

// ============================================================
// FUNCIONES DE CARGA DE DATOS (comunicacion con el backend)
// ============================================================

// Carga los elementos DISPONIBLES del usuario desde el backend.
// Hace GET a /api/game/users/83/elements
// El backend ejecuta la query Cypher que recorre (User)-[:TIENE_DISPONIBLE]->(Element)
// y devuelve los elementos como un array JSON.
async function loadUserElements() {
    const response = await fetch(`${API_URL}/game/users/${USER_ID}/elements`);
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    // Convierte la respuesta JSON a un array de objetos JavaScript
    availableElements = await response.json();
    console.log('Elementos cargados:', availableElements.length);
    // Renderiza las tarjetas en la sidebar
    renderElementsList();
}

// Carga los elementos DESCUBIERTOS del usuario.
// Hace GET a /api/game/users/83/discovered
// Actualiza el contador visible en la sidebar (<span id="discoveredCount">).
async function loadDiscoveredElements() {
    const response = await fetch(`${API_URL}/game/users/${USER_ID}/discovered`);
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    discoveredElements = await response.json();
    // Actualiza el numero del contador en el HTML
    document.getElementById('discoveredCount').textContent = discoveredElements.length;
}

// ============================================================
// RENDERIZADO DE ELEMENTOS EN LA SIDEBAR
// ============================================================

// Genera el HTML de las tarjetas de elementos y lo inyecta en el <div id="elementsList">.
// Cada tarjeta tiene:
//   - draggable="true": permite arrastrarla
//   - data-id, data-name, data-emoji: atributos HTML5 personalizados que almacenan
//     los datos del elemento. Se leen en el evento dragstart.
//   - Clase "basic" si es elemento basico (cambia el estilo visual)
function renderElementsList() {
    const listDiv = document.getElementById('elementsList');
    // .map() transforma cada elemento del array en un string HTML
    // .join('') une todos los strings en uno solo sin separador
    listDiv.innerHTML = availableElements.map(el => `
        <div class="element-card ${el.esBasico ? 'basic' : ''}"
             draggable="true"
             data-id="${el.id}"
             data-name="${el.nombre}"
             data-emoji="${el.emoji}">
            <div class="element-emoji">${el.emoji}</div>
            <div class="element-name">${el.nombre}</div>
        </div>
    `).join('');
}

// ============================================================
// DRAG & DROP (arrastrar y soltar)
// ============================================================

// Configura todos los eventos necesarios para el sistema de drag & drop.
// Se llama una sola vez al inicializar la pagina.
function setupDragAndDrop() {

    // DRAGSTART: Se dispara cuando el usuario EMPIEZA a arrastrar un elemento.
    // Se escucha en el document (delegacion de eventos) para capturar
    // cualquier tarjeta, incluidas las que se anaden dinamicamente al area de trabajo.
    document.addEventListener('dragstart', (e) => {
        if (e.target.classList.contains('element-card')) {
            // Guardamos los datos del elemento arrastrado leyendo los atributos data-*
            draggedElement = {
                id: e.target.dataset.id,       // dataset.id lee el atributo data-id
                name: e.target.dataset.name,   // dataset.name lee data-name
                emoji: e.target.dataset.emoji  // dataset.emoji lee data-emoji
            };
            // Anade clase visual de "arrastrando" (reduce opacidad, anade temblor)
            e.target.classList.add('dragging');
        }
    });

    // DRAGEND: Se dispara cuando el arrastre TERMINA (se suelta o se cancela).
    // Quitamos la clase visual de arrastre.
    document.addEventListener('dragend', (e) => {
        if (e.target.classList.contains('element-card')) {
            e.target.classList.remove('dragging');
        }
    });

    // Configuramos los eventos en los DOS slots (zonas de soltar).
    const dropZones = document.querySelectorAll('.drop-zone');
    dropZones.forEach(zone => {

        // DRAGOVER: Se dispara CONTINUAMENTE mientras un elemento se arrastra sobre el slot.
        // e.preventDefault() es OBLIGATORIO: sin el, el navegador NO permite soltar.
        // Anade clase visual "drag-over" (borde dorado parpadeante).
        zone.addEventListener('dragover', (e) => {
            e.preventDefault();
            zone.classList.add('drag-over');
        });

        // DRAGLEAVE: Se dispara cuando el elemento arrastrado SALE del slot.
        // Quita el efecto visual.
        zone.addEventListener('dragleave', () => {
            zone.classList.remove('drag-over');
        });

        // DROP: Se dispara cuando el usuario SUELTA el elemento sobre el slot.
        // e.preventDefault() evita el comportamiento por defecto del navegador.
        // Llama a fillSlot() para colocar el elemento en el slot.
        zone.addEventListener('drop', (e) => {
            e.preventDefault();
            zone.classList.remove('drag-over');

            if (draggedElement) {
                // dataset.slot contiene "1" o "2" (definido en el HTML con data-slot)
                const slotNum = zone.dataset.slot;
                fillSlot(zone, draggedElement, slotNum);
            }
        });
    });
}

// ============================================================
// GESTION DE SLOTS
// ============================================================

// Rellena visualmente un slot con el emoji del elemento y guarda la referencia.
// zone: el elemento DOM del slot
// element: objeto {id, name, emoji} del elemento arrastrado
// slotNum: "1" o "2"
function fillSlot(zone, element, slotNum) {
    // Anade clase "filled" que cambia el estilo del slot (borde solido, gradiente)
    zone.classList.add('filled');
    // Reemplaza el contenido del slot por el emoji con animacion de pop
    zone.innerHTML = `<div class="dropped-element">${element.emoji}</div>`;

    // Guarda la referencia al elemento en la variable global correspondiente
    if (slotNum === '1') {
        slot1Element = element;
    } else {
        slot2Element = element;
    }

    // Si AMBOS slots estan ocupados, habilita el boton "Combinar"
    if (slot1Element && slot2Element) {
        document.getElementById('combineBtn').disabled = false;
    }
}

// ============================================================
// COMBINACION DE ELEMENTOS (peticion al backend)
// ============================================================

// Funcion principal del juego: envia los dos elementos al backend para combinarlos.
// Se ejecuta al pulsar el boton "Combinar".
async function combineElements() {
    // Comprobacion de seguridad: no hacer nada si falta algun elemento
    if (!slot1Element || !slot2Element) return;

    console.log(`Combinando: ${slot1Element.name} + ${slot2Element.name}`);

    // Construye el objeto de peticion que el backend espera (CombinationRequest.java)
    // parseInt() convierte los IDs de string a numero (los dataset siempre son strings)
    const request = {
        userId: USER_ID,
        element1Id: parseInt(slot1Element.id),
        element2Id: parseInt(slot2Element.id)
    };

    try {
        // Envia POST a /api/game/combine con el JSON en el body.
        // El backend recibe esto en GameController.combineElements(),
        // lo pasa a GameService, busca la combinacion en Neo4j,
        // y devuelve un CombinationResult como JSON.
        const response = await fetch(`${API_URL}/game/combine`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' }, // Indica que enviamos JSON
            body: JSON.stringify(request) // Convierte el objeto JS a string JSON
        });

        if (!response.ok) throw new Error(`HTTP ${response.status}`);

        // Parsea la respuesta JSON del backend a un objeto JavaScript.
        // result tiene la forma: { resultado: {...}, esNuevo: true/false, mensaje: "..." }
        const result = await response.json();

        if (result.resultado) {
            // La combinacion produjo un resultado: mostramos la animacion
            showResult(result);

            // Si es un NUEVO descubrimiento, recargamos las listas para que
            // el nuevo elemento aparezca en la sidebar y se actualice el contador
            if (result.esNuevo) {
                await loadUserElements();
                await loadDiscoveredElements();
            }

            // Anade el elemento resultante al area de trabajo inferior
            addToWorkingArea(result.resultado);
        } else {
            // La combinacion no existe en la BD: mostramos mensaje de error
            showNoResult();
        }
    } catch (error) {
        console.error('Error:', error);
        alert('Error al combinar elementos');
    }
}

// ============================================================
// VISUALIZACION DE RESULTADOS
// ============================================================

// Muestra el resultado de una combinacion exitosa con animacion.
// El area de resultado se muestra 3 segundos y luego se oculta automaticamente.
function showResult(result) {
    const resultArea = document.getElementById('resultArea');
    const resultElement = document.getElementById('resultElement');
    const resultMessage = document.getElementById('resultMessage');

    // Coloca el emoji del resultado (dispara la animacion CSS mega-pop)
    resultElement.textContent = result.resultado.emoji;

    // Muestra el nombre + mensaje (ej: "Vapor - ¡Nuevo descubrimiento!")
    resultMessage.textContent = `${result.resultado.nombre} - ${result.mensaje}`;

    // Si es nuevo, anade la clase "new" que activa las animaciones de parpadeo y flotacion
    resultMessage.className = `result-message ${result.esNuevo ? 'new' : ''}`;

    // Hace visible el area de resultado
    resultArea.style.display = 'block';

    // Despues de 3 segundos, oculta el resultado y limpia los slots
    setTimeout(() => {
        resultArea.style.display = 'none';
        resetSlots();
    }, 3000);
}

// Muestra un mensaje cuando la combinacion no produce nada.
function showNoResult() {
    alert('Esta combinación no produce nada');
    resetSlots();
}

// Limpia ambos slots, devolviendo la interfaz a su estado inicial.
// Restaura el texto "Arrastra aqui", quita la clase "filled",
// deshabilita el boton combinar y resetea las variables de estado.
function resetSlots() {
    document.getElementById('slot1').innerHTML = '<span class="drop-hint">Arrastra aquí</span>';
    document.getElementById('slot2').innerHTML = '<span class="drop-hint">Arrastra aquí</span>';
    document.getElementById('slot1').classList.remove('filled');
    document.getElementById('slot2').classList.remove('filled');
    document.getElementById('combineBtn').disabled = true;
    slot1Element = null;
    slot2Element = null;
}

// ============================================================
// AREA DE TRABAJO
// ============================================================

// Anade un elemento al area de trabajo inferior.
// Crea una tarjeta arrastrable identica a las de la sidebar,
// para que el usuario pueda reutilizar elementos resultantes
// sin tener que buscarlos en la sidebar.
function addToWorkingArea(element) {
    const workingArea = document.getElementById('workingArea');

    // Crea un nuevo div con la misma estructura que las tarjetas de la sidebar
    const elementCard = document.createElement('div');
    elementCard.className = 'element-card';
    elementCard.draggable = true; // Permite arrastrar esta tarjeta
    // Asigna los atributos data-* para que el drag & drop funcione
    // (setupDragAndDrop lee estos atributos en el evento dragstart)
    elementCard.dataset.id = element.id;
    elementCard.dataset.name = element.nombre;
    elementCard.dataset.emoji = element.emoji;
    elementCard.innerHTML = `
        <div class="element-emoji">${element.emoji}</div>
        <div class="element-name">${element.nombre}</div>
    `;
    // Anade la tarjeta al final del area de trabajo
    workingArea.appendChild(elementCard);
}

// ============================================================
// MODAL DE DESCUBRIMIENTOS
// ============================================================

// Abre el modal que muestra todos los elementos descubiertos en cuadricula.
// Se llama al pulsar el boton "Ver descubrimientos" en la sidebar.
function showAllDiscovered() {
    const modal = document.getElementById('discoveryModal');
    const grid = document.getElementById('allDiscoveries');

    // Genera el HTML de cada elemento descubierto y lo inyecta en la cuadricula
    grid.innerHTML = discoveredElements.map(el => `
        <div class="discovery-item">
            <div class="emoji">${el.emoji}</div>
            <div class="name">${el.nombre}</div>
        </div>
    `).join('');

    // Hace visible el modal (cambia de display:none a display:flex)
    modal.style.display = 'flex';
}

// Cierra el modal de descubrimientos.
function closeModal() {
    document.getElementById('discoveryModal').style.display = 'none';
}

// ============================================================
// FUNCION DE RESET
// ============================================================

// Resetea todo el progreso del usuario. Borra los descubrimientos
// y elementos disponibles no basicos.
async function resetProgress() {
    // Pide confirmacion al usuario antes de borrar (confirm muestra un dialogo nativo)
    const confirmReset = confirm('¿RESETEAR TODO EL PROGRESO?\n\nPerderás todos los elementos descubiertos (excepto los 4 básicos).\n\n¿Estás seguro?');

    // Si el usuario pulsa "Cancelar", no hace nada
    if (!confirmReset) return;

    try {
        // Envia POST a /api/game/users/83/reset
        // El backend (GameController.resetUserProgress) ejecuta dos queries Cypher
        // que borran las relaciones DESCUBRIO y TIENE_DISPONIBLE con elementos no basicos
        const response = await fetch(`${API_URL}/game/users/${USER_ID}/reset`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' }
        });

        if (!response.ok) throw new Error(`HTTP ${response.status}`);

        alert('Progreso reseteado!\n\nVolviendo a los 4 elementos básicos...');

        // Recarga los datos desde el backend (ahora solo tendran los 4 basicos)
        await loadUserElements();
        await loadDiscoveredElements();

        // Limpia el area de trabajo (elimina todas las tarjetas)
        document.getElementById('workingArea').innerHTML = '';

        // Limpia los slots de combinacion
        resetSlots();

        console.log('Progreso reseteado correctamente');
    } catch (error) {
        console.error('Error al resetear:', error);
        alert('Error al resetear el progreso');
    }
}

// ============================================================
// EVENTOS GLOBALES DEL TECLADO Y CLICK
// ============================================================

// Cierra el modal al pulsar la tecla ESC
document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') closeModal();
});

// Cierra el modal al hacer click FUERA de su contenido (en el fondo oscuro).
// e.target es el elemento donde se hizo click. Si es el propio modal (el fondo)
// y no su contenido interno, se cierra.
document.getElementById('discoveryModal').addEventListener('click', (e) => {
    if (e.target.id === 'discoveryModal') closeModal();
});
