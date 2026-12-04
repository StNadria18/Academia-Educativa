const cursos = {
  aritmetica: { nombre: "Aritmética", grado: "3er grado" },
  comunicacion: { nombre: "Comunicación", grado: "2do grado" },
  historia: { nombre: "Historia", grado: "4to grado" },
};

const bimestres = {
  1: "Primer Bimestre",
  2: "Segundo Bimestre",
  3: "Tercer Bimestre",
  4: "Cuarto Bimestre",
};

const parametros = new URLSearchParams(window.location.search);
const curso = parametros.get("curso") || "aritmetica";
const numeroBimestre = parametros.get("bimestre") || "1";

if (
  !Object.hasOwn(cursos, curso) ||
  !Object.hasOwn(bimestres, numeroBimestre)
) {
  window.location.replace("docente-cursos-2.html");
}

const datosCurso = cursos[curso];
const cantidadSemanas = 10;
let semanaSeleccionada = 1;

const listaSemanas = document.getElementById("listaSemanas");
const listaMateriales = document.getElementById("listaMateriales");
const mensajeVacio = document.getElementById("mensajeVacio");
const tituloSemana = document.getElementById("tituloSemana");
const contadorMateriales = document.getElementById("contadorMateriales");

const botonesPestanas = document.querySelectorAll("[data-tipo]");
const formularios = document.querySelectorAll("[data-formulario]");

const formTarea = document.getElementById("formTarea");
const formQuiz = document.getElementById("formQuiz");
const formTeoria = document.getElementById("formTeoria");

const archivoTeoria = document.getElementById("archivoTeoria");
const botonQuitarTeoria = document.getElementById("quitarArchivoTeoria");
const nombreArchivoTeoria = document.getElementById("nombreArchivoTeoria");

document.getElementById("nombreCurso").textContent = datosCurso.nombre;
document.getElementById("gradoCurso").textContent = datosCurso.grado;
document.getElementById("nombreBimestre").textContent =
  bimestres[numeroBimestre];

const claveAlmacenamiento = `materiales_${curso}_bimestre_${numeroBimestre}`;

function obtenerMateriales() {
  try {
    const datos = localStorage.getItem(claveAlmacenamiento);

    if (datos) return JSON.parse(datos);
  } catch (error) {
    console.error("Error al recuperar los materiales:", error);
  }

  if (curso === "aritmetica" && numeroBimestre === "1") {
    return {
      1: [
        {
          id: "inicial-1",
          nombre: "Operaciones combinadas.pdf",
          tipo: "Teoría",
          descripcion: "Introducción a las operaciones combinadas.",
          fecha: "29/10/2026",
          archivo: "Operaciones combinadas.pdf",
        },
        {
          id: "inicial-2",
          nombre: "Ejercicios de números.docx",
          tipo: "Tarea",
          descripcion: "Resolver los ejercicios de la semana.",
          fecha: "29/10/2026",
          archivo: "Ejercicios de números.docx",
        },
      ],
      2: [
        {
          id: "inicial-3",
          nombre: "Evaluación de fracciones",
          tipo: "Quiz",
          descripcion: "Evaluación de conocimientos.",
          fecha: "29/10/2026",
          archivo: "",
        },
      ],
    };
  }

  return {};
}

let materialesPorSemana = obtenerMateriales();

function guardarMateriales() {
  try {
    localStorage.setItem(
      claveAlmacenamiento,
      JSON.stringify(materialesPorSemana),
    );
  } catch (error) {
    console.error("Error al guardar los materiales:", error);
    alert("No se pudieron guardar los datos en el navegador.");
  }
}

function crearSemanas() {
  listaSemanas.replaceChildren();

  for (let numero = 1; numero <= cantidadSemanas; numero++) {
    const boton = document.createElement("button");

    boton.type = "button";
    boton.dataset.semana = numero;
    boton.className = "btn btn-outline-primary w-100 text-start mb-2";

    boton.innerHTML = `
      <div class="d-flex align-items-center gap-3">
        <span class="badge bg-primary">${String(numero).padStart(2, "0")}</span>
        <div>
          <strong>Semana ${numero}</strong>
          <div class="small text-secondary">Material académico</div>
        </div>
      </div>
    `;

    boton.addEventListener("click", () => mostrarMateriales(numero));

    listaSemanas.appendChild(boton);
  }
}

function mostrarMateriales(numeroSemana) {
  semanaSeleccionada = numeroSemana;
  tituloSemana.textContent = `Semana ${numeroSemana}`;

  listaSemanas.querySelectorAll("[data-semana]").forEach((boton) => {
    const seleccionado = Number(boton.dataset.semana) === numeroSemana;

    boton.classList.toggle("btn-primary", seleccionado);
    boton.classList.toggle("btn-outline-primary", !seleccionado);
  });

  const materiales = materialesPorSemana[numeroSemana] || [];

  listaMateriales.replaceChildren();
  contadorMateriales.textContent = `${materiales.length} ${
    materiales.length === 1 ? "material" : "materiales"
  }`;

  mensajeVacio.classList.toggle("d-none", materiales.length > 0);

  materiales.forEach((material) => {
    listaMateriales.appendChild(crearTarjetaMaterial(material));
  });
}

function crearTarjetaMaterial(material) {
  const tarjeta = document.createElement("article");
  tarjeta.className = "card mb-3 shadow-sm";

  const iconos = { Tarea: "T", Quiz: "Q", Teoría: "L" };

  const encabezado = document.createElement("div");
  encabezado.className = "card-body";

  const fila = document.createElement("div");
  fila.className = "d-flex align-items-start gap-3";

  const icono = document.createElement("span");
  icono.className = "badge bg-primary fs-5";
  icono.textContent = iconos[material.tipo] || "A";

  const contenido = document.createElement("div");
  contenido.className = "flex-grow-1";

  const nombre = document.createElement("h5");
  nombre.className = "card-title mb-2";
  nombre.textContent = material.nombre;

  const fecha = document.createElement("p");
  fecha.className = "text-secondary small mb-2";
  fecha.textContent = `Fecha límite: ${
    material.fechaEntrega || material.fecha || "No especificada"
  }`;

  const tipo = document.createElement("span");
  tipo.className = "badge text-bg-light border mb-2";
  tipo.textContent = material.tipo;

  const detalle = document.createElement("div");
  detalle.className = "d-none mt-3";

  const descripcion = document.createElement("p");
  descripcion.textContent =
    material.descripcion || "No se registró una descripción.";

  detalle.appendChild(descripcion);

  if (material.archivo) {
    const archivo = document.createElement("p");
    archivo.textContent = `Archivo adjunto: ${material.archivo}`;
    detalle.appendChild(archivo);
  }

  if (material.codigoQuiz) {
    const codigo = document.createElement("p");
    codigo.textContent = `Código del quiz: ${material.codigoQuiz}`;
    detalle.appendChild(codigo);
  }

  if (material.cantidadPreguntas) {
    const preguntas = document.createElement("p");
    preguntas.textContent = `Cantidad de preguntas: ${material.cantidadPreguntas}`;
    detalle.appendChild(preguntas);
  }

  if (material.tiempo) {
    const tiempo = document.createElement("p");
    tiempo.textContent = `Tiempo disponible: ${material.tiempo} minutos`;
    detalle.appendChild(tiempo);
  }

  if (material.intentos) {
    const intentos = document.createElement("p");
    intentos.textContent = `Intentos permitidos: ${material.intentos}`;
    detalle.appendChild(intentos);
  }

  const botonVerMas = document.createElement("button");
  botonVerMas.type = "button";
  botonVerMas.className = "btn btn-sm btn-outline-primary";
  botonVerMas.textContent = "Ver más";

  botonVerMas.addEventListener("click", () => {
    const oculto = detalle.classList.toggle("d-none");
    botonVerMas.textContent = oculto ? "Ver más" : "Ver menos";
  });

  contenido.append(nombre, fecha, tipo, botonVerMas, detalle);
  fila.append(icono, contenido);
  encabezado.appendChild(fila);
  tarjeta.appendChild(encabezado);

  return tarjeta;
}

botonesPestanas.forEach((pestana) => {
  pestana.addEventListener("click", () => {
    const tipo = pestana.dataset.tipo;

    botonesPestanas.forEach((boton) => {
      boton.classList.toggle("active", boton === pestana);
    });

    formularios.forEach((formulario) => {
      formulario.classList.toggle(
        "d-none",
        formulario.dataset.formulario !== tipo,
      );
    });
  });
});

function agregarMaterial(nombre, tipo, descripcion, archivo, datosExtra = {}) {
  const nuevoMaterial = {
    id: crypto.randomUUID(),
    nombre,
    tipo,
    descripcion,
    fecha: new Date().toLocaleDateString("es-PE"),
    archivo,
    ...datosExtra,
  };

  materialesPorSemana[semanaSeleccionada] ??= [];

  materialesPorSemana[semanaSeleccionada].unshift(nuevoMaterial);

  guardarMateriales();
  mostrarMateriales(semanaSeleccionada);
}

function fechaEsValida(fecha) {
  const hoy = new Date();
  hoy.setHours(0, 0, 0, 0);

  const fechaActual = [
    hoy.getFullYear(),
    String(hoy.getMonth() + 1).padStart(2, "0"),
    String(hoy.getDate()).padStart(2, "0"),
  ].join("-");

  return fecha > fechaActual;
}

formTarea.addEventListener("submit", (evento) => {
  evento.preventDefault();

  const nombre = document.getElementById("nombreTarea").value.trim();
  const descripcion = document.getElementById("descripcionTarea").value.trim();
  const fechaEntrega = document.getElementById("fechaTarea").value;
  const intentos = document.getElementById("intentosTarea").value;
  const archivo = document.getElementById("archivoTarea").files[0];

  if (!fechaEsValida(fechaEntrega)) {
    alert("La fecha de entrega debe ser posterior a la fecha actual.");
    return;
  }

  agregarMaterial(nombre, "Tarea", descripcion, archivo?.name || "", {
    fechaEntrega,
    intentos: Number(intentos),
  });

  alert(`Tarea publicada en la Semana ${semanaSeleccionada}.`);

  formTarea.reset();
});

formQuiz.addEventListener("submit", (evento) => {
  evento.preventDefault();

  const nombre = document.getElementById("nombreQuiz").value.trim();
  const descripcion = document.getElementById("descripcionQuiz").value.trim();
  const fecha = document.getElementById("fechaQuiz").value;
  const preguntas = document.getElementById("cantidadPreguntas").value;
  const tiempo = document.getElementById("tiempoQuiz").value;

  if (!fechaEsValida(fecha)) {
    alert("La fecha del quiz debe ser posterior a la fecha actual.");
    return;
  }

  const codigoQuiz = `QUIZ-${Date.now().toString().slice(-6)}`;

  agregarMaterial(nombre, "Quiz", descripcion, "", {
    fechaEntrega: fecha,
    cantidadPreguntas: Number(preguntas),
    tiempo: Number(tiempo),
    codigoQuiz,
  });

  alert(`Quiz publicado en la Semana ${semanaSeleccionada}.`);

  formQuiz.reset();
});

archivoTeoria.addEventListener("change", () => {
  const archivo = archivoTeoria.files[0];

  nombreArchivoTeoria.textContent = archivo
    ? `Archivo seleccionado: ${archivo.name}`
    : "";

  botonQuitarTeoria.classList.toggle("d-none", !archivo);
});

botonQuitarTeoria.addEventListener("click", () => {
  archivoTeoria.value = "";
  nombreArchivoTeoria.textContent = "";
  botonQuitarTeoria.classList.add("d-none");
});

formTeoria.addEventListener("submit", (evento) => {
  evento.preventDefault();

  const nombre = document.getElementById("nombreTeoria").value.trim();
  const descripcion = document.getElementById("descripcionTeoria").value.trim();
  const archivo = archivoTeoria.files[0];

  agregarMaterial(nombre, "Teoría", descripcion, archivo?.name || "");

  alert(`Material teórico publicado en la Semana ${semanaSeleccionada}.`);

  formTeoria.reset();
  nombreArchivoTeoria.textContent = "";
  botonQuitarTeoria.classList.add("d-none");
});

crearSemanas();
mostrarMateriales(1);
