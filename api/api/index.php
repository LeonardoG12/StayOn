<!DOCTYPE html>
<html lang="es">

<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>StayOn</title>
  <link href="https://fonts.googleapis.com/css2?family=Roboto&display=swap" rel="stylesheet" />
  <style>
    body {
      margin: 0;
      font-family: 'Roboto', sans-serif;
      background-color: #f7fbfe;
      color: #1a1a1a;
    }

    header {
      background-color: #ffffff;
      color: #0d47a1;
      padding: 2rem 3rem;
      display: flex;
      justify-content: space-between;
      align-items: center;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
      position: sticky;
      top: 0;
      z-index: 1000;
    }

    .logo-icon {
      width: 50px;
      height: auto;
      margin-right: 1rem;
    }

    header h1 {
      margin: 0;
      font-size: 2.8rem;
      color: #0d47a1;
    }

    nav a {
      color: #0d47a1;
      margin-left: 2rem;
      text-decoration: none;
      font-weight: 500;
      font-size: 1rem;
      transition: color 0.3s ease;
    }

    nav a:hover {
      color: #007acc;
    }

    .hero {
      text-align: center;
      padding: 6rem 2rem;
      background: linear-gradient(to right, #e0f7ff, #f0fbff);
    }

    .hero h2 {
      font-size: 2.5rem;
      margin-bottom: 1rem;
      color: #01579b;
    }

    .hero p {
      font-size: 1.2rem;
      max-width: 700px;
      margin: auto;
      color: #333;
    }

    .section-title {
      font-size: 2rem;
      margin-bottom: 3rem;
      text-align: center;
      color: #0277bd;
    }

    section {
      padding: 5rem 2rem;
    }

    .features,
    .testimonials,
    .faq {
      text-align: center;
    }

    .feature-card,
    .testimonial,
    .question {
      background: white;
      border: none;
      border-radius: 12px;
      padding: 2.5rem 1.8rem;
      margin: 1rem;
      max-width: 300px;
      min-height: 260px;
      display: inline-block;
      vertical-align: top;
      box-shadow: 0 6px 20px rgba(0, 123, 255, 0.08);
      transition: transform 0.3s ease, box-shadow 0.3s ease;
    }

    .feature-card:hover,
    .testimonial:hover,
    .question:hover {
      transform: translateY(-5px);
      box-shadow: 0 10px 25px rgba(0, 123, 255, 0.15);
    }

    .feature-card h3,
    .testimonial h4,
    .question h4 {
      margin-bottom: 1rem;
      color: #0288d1;
    }

    .download {
      background: #0288d1;
      color: white;
      text-align: center;
      padding: 6rem 2rem;
    }

    .download button {
      background-color: #b3e5fc;
      color: #01579b;
      border: none;
      padding: 1rem 2.5rem;
      font-size: 1rem;
      border-radius: 50px;
      cursor: pointer;
      margin-top: 2rem;
      font-weight: bold;
      box-shadow: 0 4px 15px rgba(255, 255, 255, 0.2);
      transition: background-color 0.3s ease;
    }

    .download button:hover {
      background-color: #81d4fa;
    }

    .contact form {
      max-width: 600px;
      margin: auto;
      display: flex;
      flex-direction: column;
      gap: 1.2rem;
    }

    .contact input,
    .contact textarea {
      padding: 1rem;
      border-radius: 10px;
      border: 1px solid #b3d9f2;
      font-size: 1rem;
      background-color: #ffffff;
    }

    .contact button {
      background-color: #03a9f4;
      color: white;
      border: none;
      padding: 1rem;
      border-radius: 50px;
      cursor: pointer;
      font-size: 1rem;
      font-weight: bold;
      transition: background-color 0.3s ease;
    }

    .contact button:hover {
      background-color: #0288d1;
    }

    footer {
      background-color: #e0f2ff;
      color: #0d47a1;
      text-align: center;
      padding: 2rem 1rem;
      font-weight: 500;
    }

    .social-icons a {
      color: #0d47a1;
      margin: 0 1rem;
      font-size: 1.5rem;
      text-decoration: none;
      transition: color 0.3s ease;
    }

    .social-icons a:hover {
      color: #0288d1;
    }
  </style>
</head>

<body>

  <header>
    <div class="logo">
      <img class="logo-icon" src="resources/logo.png" onclick="logoClick()" style="cursor: pointer;" />
      <h1>StayOn</h1>
    </div>
    <nav>
      <a href="#features">Características</a>
      <a href="#testimonios">Testimonios</a>
      <a href="#faq">FAQ</a>
      <a href="#contacto">Contacto</a>
    </nav>
  </header>

  <section class="hero">
    <h2>Publica y encuentra propiedades fácilmente</h2>
    <p>StayOn te conecta con oportunidades de alquiler y venta de propiedades, de forma rápida, segura y sencilla.</p>
  </section>

  <section id="features" class="features">
    <h2 class="section-title">Características</h2>
    <div class="feature-card">
      <h3>Registro seguro</h3>
      <p>Cuentas verificadas y control de acceso eficiente.</p>
    </div>
    <div class="feature-card">
      <h3>Gestión de propiedades</h3>
      <p>Sube fotos, establece precios y detalla cada propiedad.</p>
    </div>
    <div class="feature-card">
      <h3>Mensajes internos</h3>
      <p>Comunícate sin salir de la app con propietarios e inquilinos.</p>
    </div>
    <div class="feature-card">
      <h3>Reportes y control</h3>
      <p>Reporta usuarios o propiedades con comportamiento sospechoso.</p>
    </div>
  </section>

  <section id="testimonios" class="testimonials">
    <h2 class="section-title">Lo que dicen nuestros usuarios</h2>
    <div class="testimonial">
      <h4>Ana G.</h4>
      <p>“Gracias a StayOn alquilé mi departamento en menos de una semana.”</p>
    </div>
    <div class="testimonial">
      <h4>Carlos M.</h4>
      <p>“Muy fácil de usar y me sentí seguro al contactar a los interesados.”</p>
    </div>
    <div class="testimonial">
      <h4>Luis R.</h4>
      <p>“Una app excelente para propietarios que quieren controlar sus publicaciones.”</p>
    </div>
  </section>

  <section id="faq" class="faq">
    <h2 class="section-title">Preguntas frecuentes</h2>
    <div class="question">
      <h4>¿StayOn es gratuita?</h4>
      <p>Sí, puedes registrarte, publicar y contactar sin costo.</p>
    </div>
    <div class="question">
      <h4>¿Puedo reportar publicaciones falsas?</h4>
      <p>Claro. Nuestro equipo revisará cada reporte detalladamente.</p>
    </div>
    <div class="question">
      <h4>¿Tienen app móvil?</h4>
      <p>Sí, disponible para descarga en Android y próximamente en iOS.</p>
    </div>
  </section>

  <section id="descarga" class="download">
    <h2>¿Listo para comenzar?</h2>
    <p>Descarga StayOn y encuentra tu próximo hogar o publica tus propiedades fácilmente.</p>
    <a href="resources/StayOn.apk" download style="text-decoration: none;">
      <button>Descargar App</button>
    </a>

  </section>

  <section id="contacto" class="contact">
    <h2 class="section-title">Contáctanos</h2>
    <form>
      <input type="text" placeholder="Tu nombre" required>
      <input type="email" placeholder="Tu correo" required>
      <textarea rows="5" placeholder="Tu mensaje" required></textarea>
      <button type="submit">Enviar</button>
    </form>
  </section>

  <footer>
    <p>© 2025 StayOn — Todos los derechos reservados.</p>
    <div class="social-icons">
      <a href="#" title="Facebook">📘</a>
      <a href="#" title="Twitter">🐦</a>
      <a href="#" title="Instagram">📷</a>
    </div>
  </footer>

</body>
<script>
  function logoClick() {
    window.location.href = "panel.php";
  }
</script>


</html>