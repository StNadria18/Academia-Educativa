const cursos = {
  aritmetica: {
    nombre: "Aritmética",
    grado: "3er grado",
    materiales: [
      {
        nombre: "Operaciones con fracciones",
        tipo_material: "quiz",
        fecha: "2026-11-20",
      },
      {
        nombre: "Ejercicios de números racionales",
        tipo_material: "tarea",
        fecha: "2026-11-19",
      },
      {
        nombre: "Introducción a los números",
        tipo_material: "material",
        fecha: "2026-11-18",
      },
    ],
    estudiantes: [
      "Ana Torres",
      "Luis Mendoza",
      "Carlos Pérez",
      "María López",
      "José Ramírez",
      "Lucía Flores",
      "Pedro Castillo",
      "Valeria Gómez",
      "Diego Sánchez",
      "Camila Ruiz",
      "Andrés Rojas",
      "Daniela Vega",
      "Miguel Castro",
      "Sofía Herrera",
      "Jorge Díaz",
      "Paola Fernández",
      "Ricardo Silva",
      "Gabriela León",
      "Fernando Ortiz",
      "Natalia Romero",
      "Alonso Cruz",
      "Elena Morales",
      "Bruno Reyes",
      "Isabella Chávez",
      "Mateo Navarro",
    ],
  },

  comunicacion: {
    nombre: "Comunicación",
    grado: "2do grado",
    materiales: [
      {
        nombre: "Comprensión lectora",
        tipo_material: "quiz",
        fecha: "2026-11-20",
      },
      {
        nombre: "Análisis de textos",
        tipo_material: "tarea",
        fecha: "2026-11-19",
      },
      {
        nombre: "Tipos de textos",
        tipo_material: "material",
        fecha: "2026-11-18",
      },
    ],
    estudiantes: [
      "Andrea Paredes",
      "Sebastián Flores",
      "Valentina Rojas",
      "Gabriel Torres",
      "Daniela Mendoza",
      "Mateo Castillo",
      "Camila Pérez",
      "Diego Ramírez",
      "Lucía Sánchez",
      "José Herrera",
      "Sofía Castro",
      "Carlos Vega",
      "María Díaz",
      "Pedro Ruiz",
      "Valeria León",
      "Andrés Ortiz",
      "Paola Cruz",
      "Fernando Morales",
      "Natalia Silva",
      "Bruno Gómez",
      "Elena Reyes",
      "Alonso Chávez",
      "Isabella Romero",
      "Miguel Navarro",
      "Gabriela López",
    ],
  },

  historia: {
    nombre: "Historia",
    grado: "4to grado",
    materiales: [
      {
        nombre: "Civilizaciones antiguas",
        tipo_material: "quiz",
        fecha: "2026-11-20",
      },
      {
        nombre: "Investigación sobre el Imperio Inca",
        tipo_material: "tarea",
        fecha: "2026-11-19",
      },
      {
        nombre: "Culturas precolombinas",
        tipo_material: "material",
        fecha: "2026-11-18",
      },
    ],
    estudiantes: [
      "Jorge Mendoza",
      "Lucía Torres",
      "Carlos Flores",
      "Valeria Pérez",
      "Andrés Ramírez",
      "Camila Castillo",
      "Diego Rojas",
      "Sofía Sánchez",
      "Mateo Herrera",
      "María Castro",
      "Pedro Vega",
      "Daniela Díaz",
      "José Ruiz",
      "Gabriel León",
      "Paola Ortiz",
      "Fernando Cruz",
      "Natalia Morales",
      "Bruno Silva",
      "Elena Gómez",
      "Alonso Reyes",
      "Isabella Chávez",
      "Miguel Romero",
      "Andrea Navarro",
      "Sebastián López",
      "Valentina Paredes",
    ],
  },
};

const tiposActividad = {
  quiz: {
    icono: "📝",
    nombre: "Quiz",
    clase: "bg-warning text-dark",
  },

  tarea: {
    icono: "📚",
    nombre: "Tarea",
    clase: "bg-success",
  },

  material: {
    icono: "📄",
    nombre: "Material",
    clase: "bg-primary",
  },
};

const carpetas = document.querySelectorAll(".carpeta");

const panelMateriales = document.getElementById("panelMateriales");
const nombreCursoTitulo = document.getElementById("nombreCursoTitulo");
const listaMateriales = document.getElementById("listaMateriales");
const mensajeVacio = document.getElementById("mensajeVacio");

const seccionBimestres = document.getElementById("seccionBimestres");
const tarjetasBimestre = document.querySelectorAll(".tarjeta-bimestre");

const modalEstudiantes = document.getElementById("modalEstudiantes");
const tituloModalEstudiantes = document.getElementById(
  "tituloModalEstudiantes",
);
const subtituloModalEstudiantes = document.getElementById(
  "subtituloModalEstudiantes",
);
const cantidadEstudiantes = document.getElementById("cantidadEstudiantes");
const listaEstudiantes = document.getElementById("listaEstudiantes");

const cerrarModalEstudiantes = document.getElementById(
  "cerrarModalEstudiantes",
);
const cerrarModalEstudiantesPie = document.getElementById(
  "cerrarModalEstudiantesPie",
);

function mostrarCurso(codigoCurso) {
  const curso = cursos[codigoCurso];

  if (!curso) {
    return;
  }

  panelMateriales.hidden = false;
  seccionBimestres.hidden = false;

  nombreCursoTitulo.textContent = curso.nombre;

  listaMateriales.innerHTML = "";

  if (curso.materiales.length === 0) {
    mensajeVacio.hidden = false;
    return;
  }

  mensajeVacio.hidden = true;

  curso.materiales.forEach((material) => {
    const fila = document.createElement("tr");

    const actividad = tiposActividad[material.tipo_material] || {
      icono: "📄",
      nombre: "Otro",
      clase: "bg-secondary",
    };

    fila.innerHTML = `
      <td>${curso.nombre}</td>

      <td>${curso.grado}</td>

      <td class="fw-semibold">
        ${material.nombre}
      </td>

      <td>
        <span class="badge ${actividad.clase}">
          ${actividad.icono} ${actividad.nombre}
        </span>
      </td>

      <td>
        ${material.fecha}
      </td>
    `;

    listaMateriales.appendChild(fila);
  });

  actualizarBimestres(codigoCurso);

  panelMateriales.scrollIntoView({
    behavior: "smooth",
    block: "start",
  });
}

function actualizarBimestres(codigoCurso) {
  tarjetasBimestre.forEach((tarjeta) => {
    const numeroBimestre = tarjeta.dataset.bimestre;

    tarjeta.href = `docente-cursos-bimestre.html?curso=${codigoCurso}&bimestre=${numeroBimestre}`;
  });
}

function mostrarEstudiantesCurso(codigoCurso) {
  const curso = cursos[codigoCurso];

  if (!curso) {
    return;
  }

  tituloModalEstudiantes.textContent = `Estudiantes de ${curso.nombre}`;

  subtituloModalEstudiantes.textContent = curso.grado;

  cantidadEstudiantes.textContent = `${curso.estudiantes.length} ${
    curso.estudiantes.length === 1 ? "estudiante" : "estudiantes"
  }`;

  listaEstudiantes.innerHTML = "";

  curso.estudiantes.forEach((nombre, indice) => {
    const columna = document.createElement("div");

    columna.className = "col-12 col-md-6 col-xl-4";

    columna.innerHTML = `
      <div class="card border-0 shadow-sm rounded-3 h-100">

        <div class="card-body d-flex align-items-center gap-3">

          <div
            class="bg-primary bg-opacity-10 text-primary rounded-circle
            d-flex justify-content-center align-items-center fw-bold flex-shrink-0"
            style="width: 45px; height: 45px"
          >
            ${indice + 1}
          </div>

          <div>
            <p class="fw-semibold mb-0">
              ${nombre}
            </p>

            <small class="text-secondary">
              Estudiante
            </small>
          </div>

        </div>
      </div>
    `;

    listaEstudiantes.appendChild(columna);
  });

  modalEstudiantes.classList.remove("d-none");
  modalEstudiantes.classList.add("d-flex");

  document.body.classList.add("overflow-hidden");
}

function ocultarModalEstudiantes() {
  modalEstudiantes.classList.remove("d-flex");
  modalEstudiantes.classList.add("d-none");

  document.body.classList.remove("overflow-hidden");
}

carpetas.forEach((carpeta) => {
  carpeta.addEventListener("click", (event) => {
    if (event.target.closest("[data-info-curso]")) {
      return;
    }

    mostrarCurso(carpeta.dataset.curso);
  });

  carpeta.addEventListener("keydown", (event) => {
    if (event.target.closest("[data-info-curso]")) {
      return;
    }

    if (event.key === "Enter" || event.key === " ") {
      event.preventDefault();

      mostrarCurso(carpeta.dataset.curso);
    }
  });
});

document.querySelectorAll("[data-info-curso]").forEach((icono) => {
  icono.addEventListener("click", (event) => {
    event.stopPropagation();

    mostrarEstudiantesCurso(icono.dataset.infoCurso);
  });

  icono.addEventListener("keydown", (event) => {
    if (event.key === "Enter" || event.key === " ") {
      event.preventDefault();
      event.stopPropagation();

      mostrarEstudiantesCurso(icono.dataset.infoCurso);
    }
  });
});

cerrarModalEstudiantes.addEventListener("click", ocultarModalEstudiantes);

cerrarModalEstudiantesPie.addEventListener("click", ocultarModalEstudiantes);

modalEstudiantes.addEventListener("click", (event) => {
  if (event.target === modalEstudiantes) {
    ocultarModalEstudiantes();
  }
});

document.addEventListener("keydown", (event) => {
  if (
    event.key === "Escape" &&
    !modalEstudiantes.classList.contains("d-none")
  ) {
    ocultarModalEstudiantes();
  }
});
