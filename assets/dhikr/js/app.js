// Default counters and persisted preferences.
const defaults = () => Object.keys(data).reduce((counters, key) => {
    counters[key] = { count: 0, target: data[key].target };
    return counters;
}, {});

let state = {
    active: 'astaghfirullah',
    lang: 'en',
    motion: !matchMedia('(prefers-reduced-motion: reduce)').matches,
    haptic: false,
    counters: defaults()
};

try {
    const saved = JSON.parse(localStorage.getItem('dhikr-v2'));
    if (saved) {
        state = {
            ...state,
            ...saved,
            counters: { ...defaults(), ...saved.counters }
        };
    } else {
        const legacy = JSON.parse(localStorage.getItem('dhikr-v1'));
        if (legacy) {
            state.lang = legacy.lang;
            state.motion = legacy.motion;
            state.haptic = legacy.haptic;
            state.counters.astaghfirullah = {
                count: legacy.count,
                target: legacy.target
            };
        }
    }
} catch (error) {
    // Storage may be unavailable in some browsers.
}

if (!data[state.active]) {
    state.active = 'astaghfirullah';
}

for (const key of Object.keys(data)) {
    const counter = state.counters[key] || {};
    const target = [33, 100, 200].includes(counter.target)
        ? counter.target : data[key].target;
    state.counters[key] = {
        target,
        count: Math.max(0, Math.min(target, Math.floor(Number(counter.count) || 0)))
    };
}

const current = () => state.counters[state.active];
const active = () => scenes[state.active];
let progress = current().count / current().target;
let time = 0;
let lastTime = 0;

function save() {
    try {
        localStorage.setItem('dhikr-v2', JSON.stringify(state));
    } catch (error) {
        // Keep the session working even if storage is unavailable.
    }
}

// Populate the existing dhikr dropdown.
for (const [key, dhikr] of Object.entries(data)) {
    const option = document.createElement('option');
    option.value = key;
    option.textContent = dhikr.name;
    $('choices').appendChild(option);
}

$('choices').onchange = event => {
    const key = event.target.value;
    if (!data[key] || key === state.active) return;

    active().reset();
    state.active = key;
    active().reset();
    progress = current().count / current().target;
    ui();
};

// Resize when translated text changes the available canvas height.
if (typeof ResizeObserver !== 'undefined') {
    const observer = new ResizeObserver(() => resize());
    observer.observe(canvas);
}

function ui() {
    const dhikr = data[state.active];
    const counter = current();
    const ratio = counter.count / counter.target;
    const isBengali = state.lang === 'bn';
    const verseIndex = Math.min(dhikr.verses.length - 1,
        ratio >= 0.5 ? 2 : ratio >= 0.25 ? 1 : 0);
    const verse = dhikr.verses[verseIndex];

    $('phrase').textContent = dhikr.ar;
    $('name').textContent = dhikr.name;
    $('meaning').textContent = isBengali ? dhikr.bn : dhikr.en;
    $('arabic').textContent = verse[0];
    $('translation').textContent = verse[isBengali ? 2 : 1];
    $('reference').textContent = verse[3];
    $('count').textContent = counter.count;
    $('targetText').textContent = counter.target;
    $('target').value = counter.target;
    $('bar').style.width = ratio * 100 + '%';
    $('tap').disabled = ratio >= 1;
    $('tap').textContent = ratio >= 1
        ? (isBengali ? 'সম্পন্ন' : 'Completed')
        : (isBengali ? 'যিকিরের পর চাপ দিন' : 'Tap after reciting');
    $('lang').textContent = isBengali ? 'English' : 'বাংলা';
    $('motion').textContent = 'Motion: ' + (state.motion ? 'on' : 'off');
    $('sound').textContent = 'Haptics: ' + (state.haptic ? 'on' : 'off');
    $('note').textContent = isBengali
        ? 'দৃশ্যগুলো প্রতীকী; নির্দিষ্ট সংখ্যায় পুরস্কারের প্রতিশ্রুতি নয়।'
        : 'Visual milestones are symbolic, not promises of rewards at specific counts.';

    document.querySelectorAll('.milestones span').forEach((element, index) => {
        element.textContent = dhikr.stages[index].toUpperCase();
        element.classList.toggle('active', ratio >= (index + 1) / 4);
    });

    $('choices').value = state.active;
    save();
}

// Prefer native Android feedback; retain browser compatibility.
function playHaptic() {
    if (!state.haptic) return;

    try {
        if (window.Android && typeof window.Android.vibrate === 'function') {
            window.Android.vibrate();
        } else if (typeof navigator.vibrate === 'function') {
            navigator.vibrate(12);
        }
    } catch (error) {
        // Haptic failure must never interrupt the counter.
    }
}

function increment() {
    const counter = current();
    if (counter.count >= counter.target) return;

    counter.count++;
    if (state.motion) active().onTap();
    playHaptic();
    ui();
}

$('tap').onclick = canvas.onclick = increment;
canvas.onkeydown = event => {
    if (event.key === 'Enter' || event.key === ' ') {
        event.preventDefault();
        if (!event.repeat) increment();
    }
};

// Android WebView needs WebChromeClient to display this confirmation.
$('reset').onclick = () => {
    if (current().count && !confirm('Reset this counter?')) return;
    current().count = 0;
    active().reset();
    ui();
};

$('target').onchange = event => {
    current().target = Number(event.target.value);
    current().count = Math.min(current().count, current().target);
    ui();
};

$('lang').onclick = () => {
    state.lang = state.lang === 'en' ? 'bn' : 'en';
    ui();
};

$('motion').onclick = () => {
    state.motion = !state.motion;
    active().reset();
    ui();
};

$('sound').onclick = () => {
    state.haptic = !state.haptic;
    ui();
};

// Shared animation loop for all four scenes.
function frame(now) {
    const delta = Math.min(0.05, (now - (lastTime || now)) / 1000);
    lastTime = now;

    if (!document.hidden) {
        const ratio = current().count / current().target;
        if (state.motion) {
            time += delta;
            progress += (ratio - progress) * Math.min(1, delta * 4);
        } else {
            progress = ratio;
        }

        c.save();
        active().render(progress, time, state.motion ? delta : 0);
        c.restore();
    }

    requestAnimationFrame(frame);
}

ui();
requestAnimationFrame(frame);
