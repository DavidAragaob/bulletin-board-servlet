// ===== ANIMAÇÃO DE FUNDO =====
class BackgroundAnimator {
    constructor() {
        // cores: rosa, preto, verde, preto
        this.colors = [
            [255, 0, 0], // RED
            [0, 0, 0],       // preto
            [255, 0, 0],     // verde
            [0, 0, 0]        // preto
        ];
        this.step = 0;
        this.colorIndices = [0, 1, 2, 3];
        this.gradientSpeed = 0.002;
        this.bg = document.querySelector('.login-background');
        this.animateGradient();
    }

    animateGradient() {
        if (!this.bg) return;
        const c0_0 = this.colors[this.colorIndices[0]];
        const c0_1 = this.colors[this.colorIndices[1]];
        const c1_0 = this.colors[this.colorIndices[2]];
        const c1_1 = this.colors[this.colorIndices[3]];

        const istep = 1 - this.step;
        const color1 = `rgb(${Math.round(istep*c0_0[0] + this.step*c0_1[0])},
                            ${Math.round(istep*c0_0[1] + this.step*c0_1[1])},
                            ${Math.round(istep*c0_0[2] + this.step*c0_1[2])})`;

        const color2 = `rgb(${Math.round(istep*c1_0[0] + this.step*c1_1[0])},
                            ${Math.round(istep*c1_0[1] + this.step*c1_1[1])},
                            ${Math.round(istep*c1_0[2] + this.step*c1_1[2])})`;

        this.bg.style.background = `linear-gradient(-45deg, ${color1}, ${color2})`;
        this.bg.style.backgroundSize = '400% 400%';

        this.step += this.gradientSpeed;
        if (this.step >= 1) {
            this.step %= 1;
            this.colorIndices[0] = this.colorIndices[1];
            this.colorIndices[2] = this.colorIndices[3];

            // ciclo fixo: 0→1→2→3→0...
            this.colorIndices[1] = (this.colorIndices[1] + 1) % this.colors.length;
            this.colorIndices[3] = (this.colorIndices[3] + 1) % this.colors.length;
        }

        requestAnimationFrame(() => this.animateGradient());
    }
}

// ===== PARTICULAS FLUTUANTES =====
function animateParticles() {
    const container = document.querySelector('.login-background');
    const particleCount = 30;

    // cria partículas se não existirem
    for (let i=0; i<particleCount; i++) {
        const p = document.createElement('div');
        p.className = 'particle';
        p.style.top = Math.random() * 100 + '%';
        p.style.left = Math.random() * 100 + '%';
        container.appendChild(p);
    }

    const particles = document.querySelectorAll('.particle');

    function moveParticle(p) {
        const distX = (Math.random() - 0.5) * 20;
        const distY = (Math.random() - 0.5) * 20;
        p.style.transition = `transform ${3 + Math.random()*3}s ease-in-out`;
        p.style.transform = `translate(${distX}px, ${distY}px)`;
        setTimeout(() => moveParticle(p), 3000 + Math.random()*2000);
    }

    particles.forEach(p => moveParticle(p));
}

// ===== INICIALIZAÇÃO =====
document.addEventListener('DOMContentLoaded', () => {
    new BackgroundAnimator();
    animateParticles();
});
