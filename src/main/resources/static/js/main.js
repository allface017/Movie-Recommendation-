// Mood Selection
function selectMood(mood) {
    // Simply navigate to mood page
    window.location.href = `/movies/mood/${mood}`;
}

// Logout
function handleLogout() {
    // Use form to logout via Spring Security
    window.location.href = '/logout';
}

// Display username with typing effect
function displayUsername() {
    const greeting = document.getElementById('userGreeting');
    const username = greeting?.getAttribute('data-username');
    
    if (greeting && username) {
        let index = 0;
        const text = `こんにちは、${username}さん`;
        greeting.textContent = '';
        
        function typeWriter() {
            if (index < text.length) {
                greeting.textContent += text.charAt(index);
                index++;
                setTimeout(typeWriter, 50);
            }
        }
        
        typeWriter();
    }
}

// Genre Dropdown Toggle
function initGenreDropdown() {
    const dropdownBtn = document.getElementById('genreDropdownBtn');
    const dropdownMenu = document.getElementById('genreDropdownMenu');
    
    if (dropdownBtn && dropdownMenu) {
        dropdownBtn.addEventListener('click', (e) => {
            e.stopPropagation();
            dropdownMenu.classList.toggle('show');
        });
        
        // Close dropdown when clicking outside
        document.addEventListener('click', (e) => {
            if (!dropdownBtn.contains(e.target) && !dropdownMenu.contains(e.target)) {
                dropdownMenu.classList.remove('show');
            }
        });
    }
}

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', handleLogout);
    }
    
    displayUsername();
    initGenreDropdown();
    
    // Add click handlers to mood cards
    const moodCards = document.querySelectorAll('.mood-card');
    moodCards.forEach(card => {
        const mood = card.getAttribute('data-mood');
        
        card.addEventListener('click', () => {
            selectMood(mood);
        });
        
        card.addEventListener('mouseenter', () => {
            card.style.zIndex = '10';
        });
        
        card.addEventListener('mouseleave', () => {
            card.style.zIndex = '1';
        });
    });
});
