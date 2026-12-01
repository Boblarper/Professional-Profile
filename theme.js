(() => {
  // Each entry supplies background, text, secondary text, accent, border and surface.
  const groups = {
    'Light themes': {
      Light: 'f8fafc 192536 445569 235ba8 cad5df ffffff',
      Paper: 'f6f0df 332d23 5b5240 86501e d1c7b1 fffaf0',
      Sage: 'ecf2e7 243829 455d48 356645 bacbb9 f6faf3',
      Rose: 'fceff2 441e30 704453 9d365e dec1cb fff8fa',
      Solarized: 'fdf6e3 344c52 51696e 126b85 cfc8b6 f5eedc',
      Sunset: 'fff0e5 49261f 754638 a34022 e1c1ac fff8f2'
    },
    'Dark themes': {
      Dark: '181a20 f4f5f8 b6bdc9 a7c4ff 474c58 23262f',
      Midnight: '10192d e9f1ff b5c5df 8fd3ff 394962 192640',
      Nord: '2e3440 eceff4 d8dee9 88c0d0 536077 3b4252',
      Dusk: '2d2035 f7eaf8 d6bbd6 e9a9c9 5e4567 392940',
      Forest: '13231c e7f4e8 b6d3bf 83d5a2 3a5848 203429',
      Dracula: '282a36 f8f8f2 d0cde3 bd93f9 56596d 343746',
      Gruvbox: '282828 fbf1c7 d5c4a1 fabd2f 665c54 32302f',
      Synthwave: '281737 fbeafa e1bce4 ff91e3 654673 392044',
      Ocean: '102a33 e7f7f7 b2d4d6 72dcd7 355c66 173b46',
      'High contrast': '000000 ffffff ffffff ffff00 ffffff 000000'
    },
    'Special themes': {
      Cyberpunk: 'f7ed38 241331 49344c 71145f 746934 fff892',
      Crimson: '241519 f8eae0 cfb5b6 efa29c 56343c 301c22',
      Bubblegum: 'ffdeef 50213d 783b61 932979 d89bbd ffeef7',
      Terminal: '0c130f c7f7c9 9ecda5 86ff91 38573e 142119'
    }
  };
  const palettes = Object.assign({}, ...Object.values(groups));
  const scheme = matchMedia('(prefers-color-scheme: dark)');
  const key = 'brylle-portfolio-theme';
  let selected = 'Crimson';
  try {
    const saved = localStorage.getItem(key);
    if (saved === 'System' || Object.hasOwn(palettes, saved)) selected = saved;
  } catch {}
  function apply() {
    const name = selected === 'System' ? (scheme.matches ? 'Dark' : 'Light') : selected;
    const colors = palettes[name].split(' ');
    const root = document.documentElement;
    root.setAttribute('data-theme', name);
    ['bg','text','muted','accent','line','card'].forEach((key, i) => root.style.setProperty('--'+key,'#'+colors[i]));
    root.style.colorScheme = (name in groups['Light themes'] || ['Cyberpunk','Bubblegum'].includes(name)) ? 'light' : 'dark';
    document.querySelector('meta[name="theme-color"]').content = '#'+colors[0];
  }
  apply();
  scheme.addEventListener('change', () => { if (selected === 'System') apply(); });
  document.addEventListener('DOMContentLoaded', () => {
    const toggle = document.querySelector('#theme-toggle');
    const panel = document.querySelector('#theme-menu');
    const buttons = [];
    function addOption(name) {
      const button = document.createElement('button');
      button.type = 'button';
      const dot = document.createElement('i');
      dot.setAttribute('aria-hidden','true');
      if (name !== 'System') {
        const [bg,,,accent] = palettes[name].split(' ');
        dot.style.background = 'radial-gradient(circle,#'+accent+' 30%,#'+bg+' 34%)';
      }
      button.append(dot, name);
      button.setAttribute('aria-pressed',String(name === selected));
      button.addEventListener('click', () => {
        selected = name;
        apply();
        try {localStorage.setItem(key, name);} catch {}
        buttons.forEach(item => item.setAttribute('aria-pressed',String(item === button)));
        close(true);
      });
      panel.append(button);
      buttons.push(button);
    }
    addOption('System');
    for (const [group, items] of Object.entries(groups)) {
      const heading = document.createElement('small');
      heading.textContent = group;
      panel.append(heading);
      Object.keys(items).forEach(addOption);
    }
    function close(restoreFocus) {
      panel.hidden = true;
      toggle.setAttribute('aria-expanded','false');
      if (restoreFocus) toggle.focus();
    }
    toggle.addEventListener('click', () => {
      if (!panel.hidden) return close(false);
      panel.hidden = false;
      toggle.setAttribute('aria-expanded','true');
      buttons[0].focus({preventScroll:true});
      panel.scrollTop = 0;
    });
    const control = toggle.parentElement;
    document.addEventListener('pointerdown', event => { if (!control.contains(event.target)) close(false); });
    control.addEventListener('focusout', event => { if (!control.contains(event.relatedTarget)) close(false); });
    control.addEventListener('keydown', event => {
      if (panel.hidden) return;
      if (event.key === 'Escape') {event.preventDefault(); close(true); return;}
      const i = buttons.indexOf(document.activeElement);
      const targets = {ArrowDown:(i+1)%buttons.length,ArrowUp:(i-1+buttons.length)%buttons.length,Home:0,End:buttons.length-1};
      if (Object.hasOwn(targets,event.key)) {event.preventDefault(); buttons[targets[event.key]].focus();}
    });
  });
})();
