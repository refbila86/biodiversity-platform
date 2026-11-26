document.addEventListener('DOMContentLoaded', function () {
  // Mostrar / ocultar palavra-passe
  var pw = document.getElementById('password');
  var toggle = document.getElementById('togglePw');
  if (toggle && pw) {
    toggle.addEventListener('click', function () {
      var show = pw.type === 'password';
      pw.type = show ? 'text' : 'password';
      toggle.textContent = show ? 'Ocultar' : 'Mostrar';
    });
  }

  // Aviso Caps Lock
  var caps = document.getElementById('capsHint');
  if (pw && caps) {
    var updateCaps = function (e) {
      if (typeof e.getModifierState === 'function') {
        caps.classList.toggle('on', e.getModifierState('CapsLock'));
      }
    };
    pw.addEventListener('keyup', updateCaps);
    pw.addEventListener('keydown', updateCaps);
  }

  // Spinner ao submeter
  var form = document.getElementById('loginForm');
  var btn = document.getElementById('btnLogin');
  if (form && btn) {
    form.addEventListener('submit', function () {
      btn.classList.add('loading');
      btn.disabled = true;
    });
  }

  // Pirilampos
  var layer = document.getElementById('fireflies');
  if (layer) {
    var NS = 'http://www.w3.org/2000/svg';
    for (var i = 0; i < 26; i++) {
      var c = document.createElementNS(NS, 'circle');
      var dx = (Math.random() * 70 - 35).toFixed(1) + 'px';
      var dy = (-15 - Math.random() * 45).toFixed(1) + 'px';
      c.setAttribute('cx', (Math.random() * 1600).toFixed(1));
      c.setAttribute('cy', (520 + Math.random() * 260).toFixed(1));
      c.setAttribute('r', (1.6 + Math.random() * 2).toFixed(1));
      c.setAttribute('class', 'ff');
      c.style.setProperty('--drift-x', dx);
      c.style.setProperty('--drift-y', dy);
      c.style.animationDelay = (-Math.random() * 6).toFixed(2) + 's';
      c.style.animationDuration = (4.5 + Math.random() * 3.5).toFixed(2) + 's';
      layer.appendChild(c);
    }
  }
});
// Estrelas, estrela cadente e raios do sol
document.addEventListener('DOMContentLoaded', function () {
  var scene = document.querySelector('svg.scene');
  if (!scene) { return; }
  var NS = 'http://www.w3.org/2000/svg';
  var sky = scene.querySelector('rect');
  var sun = scene.querySelector('circle.pulse');

  // Estrelas (céu escuro, parte superior)
  var stars = document.createElementNS(NS, 'g');
  for (var i = 0; i < 70; i++) {
    var s = document.createElementNS(NS, 'circle');
    s.setAttribute('cx', (Math.random() * 1600).toFixed(1));
    s.setAttribute('cy', (Math.random() * 330).toFixed(1));
    s.setAttribute('r', (0.6 + Math.random() * 1.2).toFixed(1));
    s.setAttribute('class', 'star');
    s.style.animationDelay = (-Math.random() * 3).toFixed(2) + 's';
    s.style.animationDuration = (2 + Math.random() * 3).toFixed(2) + 's';
    stars.appendChild(s);
  }
  var shoot = document.createElementNS(NS, 'line');
  shoot.setAttribute('x1', '900');
  shoot.setAttribute('y1', '60');
  shoot.setAttribute('x2', '960');
  shoot.setAttribute('y2', '33');
  shoot.setAttribute('class', 'shooting');
  stars.appendChild(shoot);
  if (sky && sky.nextSibling) {
    scene.insertBefore(stars, sky.nextSibling);
  } else {
    scene.appendChild(stars);
  }

  // Raios do sol (por trás do disco solar)
  if (sun && sun.nextElementSibling) {
    var rays = document.createElementNS(NS, 'g');
    rays.setAttribute('class', 'rays');
    rays.setAttribute('stroke', '#ffe0a0');
    rays.setAttribute('stroke-width', '4');
    rays.setAttribute('stroke-linecap', 'round');
    for (var a = 0; a < 24; a++) {
      var r = document.createElementNS(NS, 'line');
      var ang = a * Math.PI / 12;
      var len = a % 2 === 0 ? 250 : 190;
      r.setAttribute('x1', (1050 + Math.cos(ang) * 80).toFixed(1));
      r.setAttribute('y1', (560 + Math.sin(ang) * 80).toFixed(1));
      r.setAttribute('x2', (1050 + Math.cos(ang) * len).toFixed(1));
      r.setAttribute('y2', (560 + Math.sin(ang) * len).toFixed(1));
      rays.appendChild(r);
    }
    scene.insertBefore(rays, sun.nextElementSibling);
  }
});