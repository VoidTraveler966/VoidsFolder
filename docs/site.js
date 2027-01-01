// Sayfadaki deneme telefonu ve indirme düğmesi. Dışarıdan hiçbir kütüphane yok.
(function () {
  'use strict';
  var KLASORLER = ['Oyun', 'Sosyal', 'Okul', 'Araçlar', 'Medya', 'Diğer'];
  var SEKIL = {
    arti: 'M9 3h6v6h6v6h-6v6H9v-6H3V9h6z', elmas: 'M12 2l10 10-10 10L2 12z', yildiz: 'M12 2l3 7 7 .6-5.4 4.7L18.300 22 12 17.800 5.700 22l1.700-7.700L2 9.600 9 9z',
    bloklar: 'M3 12h8v9H3zM13 12h8v9h-8zM8 2h8v8H8z', balon: 'M3 4h18v13h-9l-5 4v-4H3z', kisi: 'M12 3a4.500 4.500 0 110 9 4.500 4.500 0 010-9zM3 21c0-5 4-7 9-7s9 2 9 7z',
    kalp: 'M12 21C5 15 2 12 2 8a5 5 0 0110-2 5 5 0 0110 2c0 4-3 7-10 13z', kitap: 'M2 4c4 0 7 1 9 3v14c-2-2-5-3-9-3zM22 4c-4 0-7 1-9 3v14c2-2 5-3 9-3z',
    kep: 'M12 4l11 5-11 5L1 9zM5 13l7 3 7-3v5c-4 3-10 3-14 0z', kalem: 'M3 21l1-5L16 4l4 4L8 20z', saat: 'M12 2a10 10 0 110 20 10 10 0 010-20zm-1.200 4v7.200l5 2.800 1.200-2-3.800-2.200V6z',
    simsek: 'M14 1L4 14h6l-1 9 11-14h-7z', satir: 'M3 5h18v3H3zM3 10.500h18v3H3zM3 16h12v3H3z', oynat: 'M5 3l16 9-16 9z', nota: 'M9 3l11-2v14.500a3.500 3.500 0 11-3-3.400V6L12 7v11.500A3.500 3.500 0 119 15z',
    kule: 'M6 2h3v3h2V2h2v3h2V2h3v7l-2 2v11H8V11L6 9z',
    dag: 'M1 20L9 7l5 8 3-4 6 9zM18 3a2.500 2.500 0 110 5 2.500 2.500 0 010-5z', canta: 'M8 8V6a4 4 0 018 0v2h5l-1 14H4L3 8zm2 0h4V6a2 2 0 00-4 0z', ates: 'M12 1c1 5 7 7 7 13a7 7 0 01-14 0c0-3 2-5 3-7 1 2 2 3 3 3 1-3 0-6 1-9z'
  };
  // ad, klasör, şekil, renk. Sıra, dağınık hâldeki sıradır.
  var UYGULAMALAR = [
    ['Blok', 0, 'bloklar', '#2f7d4f'], ['Mesaj', 1, 'balon', '#2b62d9'], ['Galeri', 4, 'dag', '#0f7f74'], ['Sözlük', 2, 'kitap', '#a04a12'],
    ['Saat', 3, 'saat', '#5352b8'], ['Satranç', 0, 'elmas', '#b3372f'], ['Alışveriş', 5, 'canta', '#a8520f'], ['Arkadaş', 1, 'kisi', '#7a3fb0'],
    ['Ödev', 2, 'kalem', '#1f6fa8'], ['Müzik', 4, 'nota', '#b02f73'], ['Yarış', 0, 'simsek', '#8a6a00'], ['Notlar', 3, 'satir', '#8a6a00'],
    ['Sohbet', 1, 'kalp', '#b02f73'], ['Video', 4, 'oynat', '#b3372f'], ['Sınıf', 2, 'kep', '#2f7d4f'], ['Macera', 0, 'yildiz', '#5352b8'],
    ['Fener', 3, 'ates', '#a04a12'], ['Sağlık', 5, 'arti', '#0f7f74'], ['Kule', 0, 'kule', '#2b62d9'], ['Haber', 5, 'satir', '#5c5c66']
  ];
  var tel = document.getElementById('telefon'), sahne = document.getElementById('sahne'), pencere = document.getElementById('pencere');
  var liste = document.getElementById('pencere-liste'), ayir = document.getElementById('ayir'), kapat = document.getElementById('kapat');
  var ayri = false, dokundu = false, acan = null;

  function simge(u) {
    return '<i style="background:' + u[3] + '"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="' + SEKIL[u[2]] + '"/></svg></i><span>' + u[0] + '</span>';
  }
  var klasorler = KLASORLER.map(function (ad, k) {
    var b = document.createElement('button');
    b.type = 'button'; b.className = 'klasor';
    b.innerHTML = '<b></b><span class="kad">' + ad + '</span>';
    b.style.transform = 'translate(' + yerX(k) + 'px,' + yerY(k) + 'px)';
    b.addEventListener('click', function () { dokundu = true; ac(k, b); });
    sahne.appendChild(b);
    return b;
  });
  var uygulamalar = UYGULAMALAR.map(function (u) {
    var e = document.createElement('div');
    e.className = 'uyg'; e.setAttribute('aria-hidden', 'true'); e.innerHTML = simge(u);
    sahne.appendChild(e);
    return e;
  });
  function yerX(k) { return 18 + k % 3 * 92; }
  function yerY(k) { return 132 + Math.floor(k / 3) * 130; }

  function diz() {
    var sira = tel.dataset.tarz === 'android' ? 3 : 2, sayac = [0, 0, 0, 0, 0, 0];
    var kenar = sira === 3 ? 18 : 26, ara = sira === 3 ? 4 : 6, bas = (80 - sira * kenar - (sira - 1) * ara) / 2;
    sahne.classList.toggle('ayri', ayri);
    uygulamalar.forEach(function (e, i) {
      var x, y, o = 1, b = 1;
      if (ayri) {
        var k = UYGULAMALAR[i][1], n = sayac[k]++;
        b = kenar / 46;
        x = yerX(k) + bas + n % sira * (kenar + ara);
        y = yerY(k) + bas + Math.floor(n / sira) * (kenar + ara);
        if (n >= sira * sira) { o = 0; x = yerX(k) + 27; y = yerY(k) + 27; }
      } else { x = 16 + i % 4 * 74; y = 34 + Math.floor(i / 4) * 94; }
      e.style.transitionDelay = ayri ? i * 18 + 'ms' : '0ms';
      e.style.opacity = o;
      e.style.transform = 'translate(' + x + 'px,' + y + 'px) scale(' + b + ')';
    });
    ayir.textContent = ayri ? 'Dağıt' : 'Klasörle';
  }
  function ac(k, dugme) {
    acan = dugme;
    document.getElementById('pencere-ad').textContent = KLASORLER[k];
    liste.innerHTML = UYGULAMALAR.filter(function (u) { return u[1] === k; }).map(function (u) { return '<li>' + simge(u) + '</li>'; }).join('');
    pencere.hidden = false; sahne.inert = true; kapat.focus({ preventScroll: true });
  }
  function kapa() {
    if (pencere.hidden) return;
    pencere.hidden = true; sahne.inert = false;
    if (acan) acan.focus({ preventScroll: true });
  }
  kapat.addEventListener('click', kapa);
  tel.addEventListener('click', function (e) { if (!pencere.hidden && !pencere.contains(e.target) && !e.target.closest('.klasor')) kapa(); });
  document.addEventListener('keydown', function (e) { if (e.key === 'Escape') kapa(); });
  ayir.addEventListener('click', function () { dokundu = true; kapa(); ayri = !ayri; diz(); ayir.focus({ preventScroll: true }); });
  document.querySelectorAll('[data-sec]').forEach(function (b) {
    b.addEventListener('click', function () {
      dokundu = true; ayri = true;
      tel.dataset.tarz = b.dataset.sec;
      document.querySelectorAll('[data-sec]').forEach(function (d) { d.setAttribute('aria-pressed', d === b); });
      diz();
    });
  });

  // Telefon görününce bir kez kendisi ayırır.
  ayri = matchMedia('(prefers-reduced-motion: reduce)').matches;
  diz();
  if (!ayri) {
    var goz = new IntersectionObserver(function (g) {
      if (!g[0].isIntersecting) return;
      goz.disconnect();
      setTimeout(function () { if (!dokundu) { ayri = true; diz(); } }, 1100);
    }, { threshold: .5 });
    goz.observe(tel);
  }

  // Yeni sürüm çıkınca düğme kendiliğinden ona döner. Olmazsa sayfadaki link kalır.
  fetch('https://api.github.com/repos/VoidTraveler966/VoidsFolder/releases/latest').then(function (c) { return c.ok ? c.json() : null; }).then(function (s) {
    var d = s && s.assets.filter(function (a) { return /^voids-folder-.+\.apk$/.test(a.name); })[0];
    if (!d) return;
    document.querySelectorAll('[data-indir]').forEach(function (a) { a.href = d.browser_download_url; });
    document.querySelector('[data-surum]').textContent = s.tag_name.replace(/^v/, '');
    document.querySelector('[data-boyut]').textContent = Math.round(d.size / 1024) + ' KB';
  }).catch(function () {});
})();
