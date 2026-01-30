// Panel Switching
function switchPanel(panel) {
    const loginPanel = document.getElementById('loginPanel');
    const registerPanel = document.getElementById('registerPanel');
    
    if (panel === 'register') {
        loginPanel.classList.remove('active');
        registerPanel.classList.add('active');
    } else {
        registerPanel.classList.remove('active');
        loginPanel.classList.add('active');
    }
    
    // Animate card flip effect
    const authCard = document.getElementById('authCard');
    authCard.style.animation = 'cardFlip 0.6s cubic-bezier(0.34, 1.56, 0.64, 1)';
    setTimeout(() => {
        authCard.style.animation = '';
    }, 600);
}

// Add animations to CSS
if (!document.getElementById('panel-animations')) {
    const style = document.createElement('style');
    style.id = 'panel-animations';
    style.textContent = `
        @keyframes cardFlip {
            0% { transform: rotateY(0deg); }
            50% { transform: rotateY(10deg); }
            100% { transform: rotateY(0deg); }
        }
    `;
    document.head.appendChild(style);
}

// Ticket Number Generator  
function generateTicketNumber() {
    const ticketNumber = document.getElementById('ticketNumber');
    if (ticketNumber) {
        const number = String(Math.floor(Math.random() * 999) + 1).padStart(3, '0');
        ticketNumber.textContent = number;
    }
}

// Input Animations
function setupInputAnimations() {
    const inputs = document.querySelectorAll('.form-input');
    
    inputs.forEach(input => {
        input.addEventListener('focus', function() {
            const wrapper = this.parentElement;
            wrapper.style.transform = 'scale(1.02)';
            wrapper.style.transition = 'transform 0.3s cubic-bezier(0.34, 1.56, 0.64, 1)';
        });
        
        input.addEventListener('blur', function() {
            this.parentElement.style.transform = 'scale(1)';
        });
        
        input.addEventListener('input', function() {
            if (this.value.length > 0) {
                this.style.fontWeight = '500';
            } else {
                this.style.fontWeight = '400';
            }
        });
    });
}

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    generateTicketNumber();
    setupInputAnimations();
});

// Expose switchPanel globally
window.switchPanel = switchPanel;
