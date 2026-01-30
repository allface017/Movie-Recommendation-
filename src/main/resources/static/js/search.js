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
        const parts = posterSrc.split('/t/p/');
        if (parts.length > 1) {
            posterPath = parts[1].substring(4); // Remove 'w500' and keep the rest
        }
    }
    
    // Show loading state
    const originalText = button.innerHTML;
    button.innerHTML = '<span>追加中...</span>';
    button.disabled = true;
    
    fetch('/api/watchlist', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        credentials: 'same-origin', // Include session cookie
        body: JSON.stringify({
            movieId: parseInt(movieId),
            title: movieTitle,
            posterPath: posterPath
        })
    })
    .then(response => {
        if (!response.ok) {
            if (response.status === 401 || response.status === 403) {
                showToast('ログインが必要です');
                setTimeout(() => {
                    window.location.href = '/login';
                }, 1500);
                return Promise.reject('Unauthorized');
            }
            return response.json().then(data => Promise.reject(data));
        }
        return response.json();
    })
    .then(data => {
        showToast('✓ リストに追加しました');
        button.innerHTML = '<span>✓ 追加済み</span>';
        button.style.background = 'linear-gradient(135deg, #28a745, #20c997)';
        
        // Re-enable after delay
        setTimeout(() => {
            button.disabled = false;
        }, 2000);
    })
    .catch(error => {
        if (error === 'Unauthorized') {
            return;
        }
        console.error('Error:', error);
        if (error.error && error.error.includes('already')) {
            showToast('すでにリストに追加されています');
            button.innerHTML = '<span>✓ 追加済み</span>';
            button.style.background = 'linear-gradient(135deg, #28a745, #20c997)';
        } else {
            showToast('エラーが発生しました');
            button.innerHTML = originalText;
        }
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

// Sort change handler for genre pages, search, and mood
function initSortHandler() {
    const sortSelect = document.getElementById('sortSelect');
    
    if (sortSelect) {
        sortSelect.addEventListener('change', function() {
            const selectedGenres = this.getAttribute('data-selected-genres');
            const currentPage = this.getAttribute('data-current-page') || '1';
            const sortBy = this.value;
            const isMultiGenre = this.getAttribute('data-multi-genre') === 'true';
            const isSearch = this.getAttribute('data-search') === 'true';
            const query = this.getAttribute('data-query');
            const isMoodSearch = this.getAttribute('data-mood-search') === 'true';
            const mood = this.getAttribute('data-mood');
            
            if (isMoodSearch && mood) {
                // Mood search with genre filter
                if (selectedGenres && selectedGenres.length > 0) {
                    const genreIds = selectedGenres.split(',');
                    const genreParams = genreIds.map(id => `genreIds=${id}`).join('&');
                    window.location.href = `/movies/mood/${mood}?${genreParams}&sortBy=${sortBy}&page=${currentPage}`;
                } else {
                    // Just mood, no additional genres
                    window.location.href = `/movies/mood/${mood}?sortBy=${sortBy}&page=${currentPage}`;
                }
            } else if (isSearch && query) {
                // Search with genre filter
                if (selectedGenres && selectedGenres.length > 0) {
                    const genreIds = selectedGenres.split(',');
                    const genreParams = genreIds.map(id => `genreIds=${id}`).join('&');
                    window.location.href = `/search?q=${encodeURIComponent(query)}&${genreParams}&sortBy=${sortBy}&page=${currentPage}`;
                } else {
                    // Search without genre filter (no sorting)
                    window.location.href = `/search?q=${encodeURIComponent(query)}&page=${currentPage}`;
                }
            } else if (isMultiGenre || selectedGenres.includes(',')) {
                // Multiple genres
                const genreIds = selectedGenres.split(',');
                const params = genreIds.map(id => `ids=${id}`).join('&');
                window.location.href = `/movies/genres?${params}&sortBy=${sortBy}&page=${currentPage}`;
            } else {
                // Single genre
                window.location.href = `/movies/genre/${selectedGenres}?sortBy=${sortBy}&page=${currentPage}`;
            }
        });
    }
}

// Genre tag remove handler
function initGenreTagHandlers() {
    const removeButtons = document.querySelectorAll('.genre-tag-remove');
    
    removeButtons.forEach(button => {
        button.addEventListener('click', function(e) {
            e.preventDefault();
            const genreIdToRemove = parseInt(this.getAttribute('data-genre-id'));
            const selectedGenres = this.getAttribute('data-selected-genres').split(',').map(id => parseInt(id));
            const isSearch = this.getAttribute('data-search') === 'true';
            const query = this.getAttribute('data-query');
            const isMoodSearch = this.getAttribute('data-mood-search') === 'true';
            const mood = this.getAttribute('data-mood');
            
            const updatedGenres = selectedGenres.filter(id => id !== genreIdToRemove);
            
            if (isMoodSearch && mood) {
                // Mood search with genre filter
                if (updatedGenres.length <= 1) {
                    // Only base mood genre left or no genres
                    window.location.href = `/movies/mood/${mood}`;
                } else {
                    // Multiple genres remaining
                    const genreParams = updatedGenres.map(id => `genreIds=${id}`).join('&');
                    window.location.href = `/movies/mood/${mood}?${genreParams}`;
                }
            } else if (isSearch && query) {
                // Search with genre filter
                if (updatedGenres.length === 0) {
                    // No genres, just search
                    window.location.href = `/search?q=${encodeURIComponent(query)}`;
                } else {
                    // Search with remaining genres
                    const genreParams = updatedGenres.map(id => `genreIds=${id}`).join('&');
                    window.location.href = `/search?q=${encodeURIComponent(query)}&${genreParams}`;
                }
            } else {
                // Normal genre browsing
                if (updatedGenres.length === 0) {
                    // No genres left, redirect to home
                    window.location.href = '/home';
                } else if (updatedGenres.length === 1) {
                    // Single genre left, use single genre URL
                    window.location.href = `/movies/genre/${updatedGenres[0]}`;
                } else {
                    // Multiple genres, use multi-genre URL
                    const params = updatedGenres.map(id => `ids=${id}`).join('&');
                    window.location.href = `/movies/genres?${params}`;
                }
            }
        });
    });
}

// Add genre handler
function initAddGenreHandler() {
    const addGenreBtn = document.getElementById('addGenreBtn');
    const genreSelector = document.getElementById('genreSelector');
    
    if (addGenreBtn && genreSelector) {
        addGenreBtn.addEventListener('click', function() {
            if (genreSelector.style.display === 'none') {
                genreSelector.style.display = 'block';
            } else {
                genreSelector.style.display = 'none';
            }
        });
        
        const genreOptions = document.querySelectorAll('.genre-option');
        genreOptions.forEach(option => {
            option.addEventListener('click', function() {
                const newGenreId = this.getAttribute('data-genre-id');
                const sortSelect = document.getElementById('sortSelect');
                const isSearch = sortSelect && sortSelect.getAttribute('data-search') === 'true';
                const query = sortSelect ? sortSelect.getAttribute('data-query') : null;
                const isMoodSearch = sortSelect && sortSelect.getAttribute('data-mood-search') === 'true';
                const mood = sortSelect ? sortSelect.getAttribute('data-mood') : null;
                const selectedGenres = sortSelect ? 
                    sortSelect.getAttribute('data-selected-genres').split(',').filter(id => id.length > 0) : [];
                
                selectedGenres.push(newGenreId);
                
                if (isMoodSearch && mood) {
                    // Mood search with genre filter
                    const genreParams = selectedGenres.map(id => `genreIds=${id}`).join('&');
                    window.location.href = `/movies/mood/${mood}?${genreParams}`;
                } else if (isSearch && query) {
                    // Search with genre filter
                    const genreParams = selectedGenres.map(id => `genreIds=${id}`).join('&');
                    window.location.href = `/search?q=${encodeURIComponent(query)}&${genreParams}`;
                } else {
                    // Normal genre browsing
                    const params = selectedGenres.map(id => `ids=${id}`).join('&');
                    window.location.href = `/movies/genres?${params}`;
                }
            });
        });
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
    
    // Initialize handlers
    initSortHandler();
    initGenreTagHandlers();
    initAddGenreHandler();
});
