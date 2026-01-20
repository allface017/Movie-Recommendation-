// Add to Watch List functionality
function addToWatchList(event, button) {
    event.preventDefault();
    event.stopPropagation();
    
    const movieId = button.getAttribute('data-movie-id');
    const movieCard = button.closest('.movie-card');
    const movieTitle = movieCard.querySelector('.movie-title').textContent;
    const posterImg = movieCard.querySelector('.movie-poster');
    const posterSrc = posterImg.src;
    
    // Extract poster path from full URL
    let posterPath = '';
    if (posterSrc.includes('image.tmdb.org')) {
        posterPath = posterSrc.split('/t/p/')[1].replace('w500', '');
    }
    
    // Get token from localStorage
    const token = localStorage.getItem('token');
    
    if (!token) {
        showToast('ログインが必要です');
        setTimeout(() => {
            window.location.href = '/login';
        }, 1500);
        return;
    }
    
    // Show loading state
    const originalText = button.innerHTML;
    button.innerHTML = '<span>追加中...</span>';
    button.disabled = true;
    
    fetch('/api/watchlist', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': 'Bearer ' + token
        },
        body: JSON.stringify({
            movieId: parseInt(movieId),
            title: movieTitle,
            posterPath: posterPath
        })
    })
    .then(response => response.json().then(data => ({status: response.status, body: data})))
    .then(result => {
        if (result.status === 200) {
            showToast('✓ リストに追加しました');
            button.innerHTML = '<span>✓ 追加済み</span>';
            button.style.background = 'linear-gradient(135deg, #28a745, #20c997)';
            
            // Re-enable after delay
            setTimeout(() => {
                button.disabled = false;
            }, 2000);
        } else if (result.status === 400 && result.body.error && result.body.error.includes('already')) {
            showToast('すでにリストに追加されています');
            button.innerHTML = '<span>✓ 追加済み</span>';
            button.style.background = 'linear-gradient(135deg, #28a745, #20c997)';
            button.disabled = false;
        } else if (result.status === 401) {
            showToast('ログインが必要です');
            setTimeout(() => {
                window.location.href = '/login';
            }, 1500);
        } else {
            throw new Error(result.body.error || 'Failed to add to watchlist');
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showToast('エラーが発生しました');
        button.innerHTML = originalText;
        button.disabled = false;
    });
}

// Show toast notification
function showToast(message) {
    const toast = document.getElementById('toast');
    const toastMessage = document.getElementById('toastMessage');
    
    if (toast && toastMessage) {
        toastMessage.textContent = message;
        toast.classList.add('show');
        
        setTimeout(() => {
            toast.classList.remove('show');
        }, 3000);
    }
}

// Initialize movie card animations
document.addEventListener('DOMContentLoaded', () => {
    const movieCards = document.querySelectorAll('.movie-card');
    
    // Stagger animation for movie cards
    movieCards.forEach((card, index) => {
        card.style.animationDelay = `${0.1 * index}s`;
    });
    
    // Add click handlers to watchlist buttons
    const watchlistButtons = document.querySelectorAll('.btn-watchlist');
    watchlistButtons.forEach(button => {
        button.addEventListener('click', (event) => {
            addToWatchList(event, button);
        });
    });
    
    // Add hover effects
    movieCards.forEach(card => {
        card.addEventListener('mouseenter', () => {
            card.style.zIndex = '10';
        });
        
        card.addEventListener('mouseleave', () => {
            setTimeout(() => {
                card.style.zIndex = '1';
            }, 400);
        });
    });
});
