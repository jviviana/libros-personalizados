package com.proyecto.generador.service;

import java.util.List;
import java.util.Map;

// Banco de textos del generador. Reglas para agregar textos nuevos:
// - No usar palabras con género para el protagonista (nada de "cansado" o "lo acompañó").
// - Usar {tema} después de "sobre", "con" o "en" ("de" y "a" suenan mal con temas como "el mar").
// - Los de "medio" salen en cualquier orden: no deben depender unos de otros.
// - En "medio" debe haber al menos 10: un libro de 12 capítulos tiene 10 intermedios.
final class Narrativa {

    // Textos para el primer capítulo, los intermedios y el último.
    record Textos(List<String> inicio, List<String> medio, List<String> fin) {
    }

    private Narrativa() {
    }

    // Escenas que sirven para cualquier tono.
    static final Textos ESCENAS = new Textos(
            List.of(
                    "Todo empezó una mañana cualquiera, con la luz entrando por la ventana y un cuaderno abierto sobre la mesa. En la primera página, {protagonista} había escrito una sola pregunta sobre {tema}.",
                    "En su barrio todos conocían a {protagonista} por su costumbre de hacer preguntas. Pero había una, sobre {tema}, que nadie había sabido responder.",
                    "Aquella tarde llovía, y las gotas marcaban el ritmo en el techo. {protagonista} miraba por la ventana mientras una idea sobre {tema} le daba vueltas en la cabeza."),
            List.of(
                    "A mitad del día apareció una vecina mayor, de esas que escuchan más de lo que hablan. «Cuéntamelo desde el principio», le dijo, y {protagonista} se sentó a su lado.",
                    "Sobre la mesa había una nota doblada en cuatro. {protagonista} la abrió despacio y leyó: «Empieza por lo más pequeño».",
                    "{protagonista} hizo una lista con tres columnas: lo que sabía, lo que no sabía y lo que le daba miedo preguntar. La tercera resultó ser la más larga.",
                    "El camino hasta el parque nunca le había parecido tan largo. En cada esquina, {protagonista} recordaba un detalle que antes había pasado por alto.",
                    "Esa noche costó dormir. Con la lámpara encendida, {protagonista} repasó cada decisión como quien arma un rompecabezas.",
                    "Un viejo reloj se había detenido en la sala. Al darle cuerda, {protagonista} entendió que algunas cosas solo avanzan cuando alguien da el primer impulso.",
                    "Su mejor amigo llegó sin avisar, con dos panes calientes y muchas preguntas. Hablaron hasta que se hizo de noche.",
                    "El primer intento salió mal. El segundo, un poco menos. Antes del tercero, {protagonista} se detuvo a pensar qué podía cambiar.",
                    "En la biblioteca encontró un libro con notas en los márgenes. Alguien, mucho tiempo atrás, también se había hecho preguntas sobre {tema}.",
                    "De pronto se fue la luz en toda la cuadra. En medio del silencio, {protagonista} pudo escuchar por fin sus propias ideas.",
                    "Había dos caminos: uno corto y conocido, otro largo y lleno de dudas. {protagonista} miró los dos durante un buen rato antes de dar un paso."),
            List.of(
                    "Al caer la tarde, {protagonista} volvió a abrir el cuaderno donde guardaba sus ideas. Debajo de todo lo que había escrito sobre {tema}, por fin pudo anotar una respuesta.",
                    "La calle era la misma de siempre, con sus mismas puertas y sus mismos árboles. Quien había cambiado era {protagonista}, y se le notaba en la forma de caminar.",
                    "Esa noche hubo cena larga y muchas voces alrededor de la mesa. Cuando le pidieron que contara su historia con {tema}, {protagonista} sonrió y empezó por el principio."));

    // Desarrollo de cada capítulo según el tono elegido en el formulario.
    static final Map<String, Textos> POR_TONO = Map.of(
            "divertido", new Textos(
                    List.of(
                            "El plan era perfecto, salvo por un detalle: no había plan. Aun así, {protagonista} lo anunció en voz alta, y hasta el gato pareció levantar una ceja.",
                            "Para pensar mejor, {protagonista} se puso un calcetín de cada color. No ayudó en nada, pero el día empezó con una carcajada."),
                    List.of(
                            "Entonces sonó un estornudo tan fuerte que volaron todos los papeles. Recogerlos tomó diez minutos; dejar de reír, veinte.",
                            "{protagonista} quiso apoyarse en la pared con aire misterioso, pero la pared era una cortina.",
                            "El almuerzo terminó en el techo. Nadie supo explicar cómo, y {protagonista} prefirió no mirar hacia arriba.",
                            "Un perro se llevó su zapato justo en el momento más serio. La persecución dio tres vueltas a la manzana.",
                            "Intentó silbar para disimular, pero le salió un sonido de tetera. Todos buscaron la cocina.",
                            "Había preparado un discurso elegante. Lo único que logró decir fue «¡calabaza!», y nadie se atrevió a preguntar por qué.",
                            "El mapa estaba al revés. Eso explicaba muchas cosas, sobre todo la gallina.",
                            "{protagonista} contó hasta tres para darse valor. Después contó hasta diez. Al llegar a cincuenta ya le había dado hambre.",
                            "Se escondió detrás de una planta muy pequeña. Se le veían los pies, los codos y la sonrisa, pero nadie quiso arruinarle el truco.",
                            "La silla crujió, la mesa crujió y, por solidaridad, también crujió la puerta. Fue imposible mantener la seriedad."),
                    List.of(
                            "Hubo aplausos, abrazos y un pastel que se cayó al suelo. {protagonista} declaró que así sabía mejor, y nadie pudo contener la risa.",
                            "Desde entonces, cada vez que alguien menciona lo ocurrido, {protagonista} responde muy en serio: «Todo estaba calculado». Y todos se ríen, porque saben que no.")),
            "emotivo", new Textos(
                    List.of(
                            "A nadie le había contado lo que sentía. Lo guardaba en silencio, como se guardan las cartas que todavía no tienen destinatario.",
                            "Sintió un nudo en la garganta y no supo ponerle nombre. Solo supo que algo importante estaba por empezar."),
                    List.of(
                            "Las lágrimas llegaron sin permiso. {protagonista} las dejó salir y descubrió que, después, se respiraba mejor.",
                            "Pensó en su abuela, que siempre decía que pedir ayuda también es una forma de valentía.",
                            "Alguien le tomó la mano sin decir nada. A veces, ese silencio vale más que cualquier consejo.",
                            "Le dolió reconocerlo, pero decirlo en voz alta hizo que pesara un poco menos.",
                            "Encontró una foto vieja entre las páginas de un libro. En ella, su propia sonrisa de la infancia parecía darle ánimo.",
                            "«Perdón», susurró. Era una palabra pequeña, pero había tardado mucho en encontrarla.",
                            "Por primera vez en mucho tiempo, {protagonista} se habló con cariño, como le hablaría a alguien a quien quiere.",
                            "Recibió un abrazo de esos que duran lo necesario. Cuando terminó, el miedo seguía ahí, aunque mucho más pequeño.",
                            "Escribió una carta que quizá nunca enviaría. Al firmarla, sintió que una parte de su corazón volvía a su lugar.",
                            "Miró el cielo y pensó en todo lo que había callado. Aquella noche decidió no volver a cargar con todo en soledad."),
                    List.of(
                            "No todo era perfecto, y ya no hacía falta que lo fuera. {protagonista} cerró los ojos, dio las gracias en silencio y sintió paz.",
                            "Guardó aquel recuerdo en el lugar donde se guardan las cosas que importan. Sabía que, en los días difíciles, siempre podría volver a él.")),
            "aventurero", new Textos(
                    List.of(
                            "Preparó una mochila con una linterna, una cuerda y medio pan. Después cruzó la puerta sin mirar atrás.",
                            "Más allá de la última casa empezaba un sendero que no salía en ningún mapa. {protagonista} apretó los puños y dio el primer paso."),
                    List.of(
                            "El puente se balanceaba sobre el vacío y le faltaban tablas. {protagonista} cruzó contando cada paso, sin soltar la cuerda.",
                            "Un rugido sacudió las ramas. Hubo que correr, saltar un arroyo y esconderse bajo las raíces de un árbol enorme.",
                            "En la pared de la cueva brillaban unas marcas antiguas. Al tocarlas, una puerta de piedra comenzó a moverse.",
                            "La tormenta llegó sin aviso. Con el viento en contra, {protagonista} siguió la única luz que se veía a lo lejos.",
                            "La cuerda se rompió, pero sus manos alcanzaron el borde justo a tiempo. Abajo, las piedras tardaron mucho en tocar el fondo.",
                            "Las huellas terminaban de golpe frente a un río oscuro. Con dos troncos y mucha paciencia, {protagonista} construyó una balsa.",
                            "Alguien le seguía los pasos desde la colina. {protagonista} apagó la linterna y contuvo la respiración.",
                            "Desde la cima se veía todo el valle. Todavía faltaba la mitad del recorrido, y el sol ya empezaba a bajar.",
                            "La llave encajó al tercer intento. Detrás de la puerta no había un tesoro, sino otro pasadizo.",
                            "La niebla borró el sendero por completo. Solo quedaba confiar en la brújula y en el propio instinto."),
                    List.of(
                            "Dejó la mochila junto a la puerta, todavía cubierta de polvo. Esa noche, sin embargo, {protagonista} desplegó un mapa nuevo sobre la mesa.",
                            "Las botas estaban gastadas y las manos llenas de rasguños, pero la mirada le brillaba. Ninguna montaña volvería a parecerle demasiado alta.")),
            "educativo", new Textos(
                    List.of(
                            "{protagonista} decidió empezar como empiezan los buenos investigadores: observando con atención y anotando sin prisa.",
                            "¿Qué sabemos en realidad sobre {tema}? {protagonista} escribió la pregunta en grande y la pegó en la pared."),
                    List.of(
                            "Descubrió que un problema grande se entiende mejor cuando se divide en partes pequeñas. Así, cada parte deja de asustar.",
                            "Comparó dos respuestas distintas y notó que ambas tenían algo de razón. Escuchar más de una opinión le ayudó a pensar mejor.",
                            "Buscó la misma información en tres lugares diferentes. Cuando los tres coincidieron, pudo confiar en ella.",
                            "Se equivocó, revisó sus notas y encontró el punto exacto del error. Equivocarse también daba pistas.",
                            "Intentó explicárselo a una niña más pequeña. Al buscar palabras sencillas, {protagonista} terminó por entenderlo de verdad.",
                            "Hizo un dibujo con flechas para unir causas y consecuencias. De repente, lo que parecía un enredo tenía orden.",
                            "Practicó diez minutos cada día. Al cabo de una semana, lo difícil empezó a salir casi sin esfuerzo.",
                            "Antes de dar algo por cierto, se preguntó: «¿Cómo lo sé?». Esa pregunta le evitó más de una confusión.",
                            "Su maestra no le dio la respuesta, sino otra pregunta. Era justo lo que hacía falta para seguir pensando.",
                            "Marcó en un calendario cada pequeño avance. Ver el progreso le dio ganas de continuar."),
                    List.of(
                            "Al final, {protagonista} resumió en una hoja todo lo que había aprendido sobre {tema}. Y tú, ¿qué escribirías en la tuya?",
                            "Aprender no había sido llegar a una respuesta, sino hacerse mejores preguntas. {protagonista} ya tenía lista la siguiente.")));
}
