const MESSAGES = [
    "🍵 Whisking up good vibes for your day!",
    "☕ Espresso yourself! Have a wonderful day ahead.",
    "🌿 May your matcha be smooth and your day be bright.",
    "🥤 Sipping on sunshine and iced slushies!",
    "🥛 A creamy milkshake a day keeps the blues away.",
    "☕ Rise and grind—or rise and sip a creamy latte!",
    "🍵 Green tea magic in every single sip.",
    "🍰 Life is short, eat the pastry and drink the matcha.",
    "☕ Your favorite café is calling your name today.",
    "🌿 Stay grounded like ceremonial grade matcha."
];

// IndexedDB Setup for virtually unlimited storage (1000+ entries with photos)
const DB_NAME = 'MatchaDB';
const STORE_NAME = 'matchas';
let db = null;

function openDB() {
    return new Promise((resolve, reject) => {
        if (db) {
            resolve(db);
            return;
        }
        const request = indexedDB.open(DB_NAME, 1);
        request.onerror = () => reject(request.error);
        request.onsuccess = () => {
            db = request.result;
            resolve(db);
        };
        request.onupgradeneeded = (event) => {
            const database = event.target.result;
            if (!database.objectStoreNames.contains(STORE_NAME)) {
                database.createObjectStore(STORE_NAME, { keyPath: 'id' });
            }
        };
    });
}

async function getAllMatchas() {
    const database = await openDB();
    return new Promise((resolve, reject) => {
        const transaction = database.transaction(STORE_NAME, 'readonly');
        const store = transaction.objectStore(STORE_NAME);
        const request = store.getAll();
        request.onsuccess = () => {
            let records = request.result || [];
            records.sort((a, b) => b.date - a.date);
            resolve(records);
        };
        request.onerror = () => reject(request.error);
    });
}

async function saveMatcha(matcha) {
    const database = await openDB();
    return new Promise((resolve, reject) => {
        const transaction = database.transaction(STORE_NAME, 'readwrite');
        const store = transaction.objectStore(STORE_NAME);
        const request = store.put(matcha);
        request.onsuccess = () => resolve();
        request.onerror = () => reject(request.error);
    });
}

async function deleteMatcha(id) {
    const database = await openDB();
    return new Promise((resolve, reject) => {
        const transaction = database.transaction(STORE_NAME, 'readwrite');
        const store = transaction.objectStore(STORE_NAME);
        const request = store.delete(id);
        request.onsuccess = () => resolve();
        request.onerror = () => reject(request.error);
    });
}

async function migrateFromLocalStorageIfNeeded() {
    const oldData = localStorage.getItem('matchas');
    if (oldData) {
        try {
            const parsed = JSON.parse(oldData);
            if (Array.isArray(parsed) && parsed.length > 0) {
                const database = await openDB();
                const transaction = database.transaction(STORE_NAME, 'readwrite');
                const store = transaction.objectStore(STORE_NAME);
                for (const m of parsed) {
                    store.put(m);
                }
                localStorage.removeItem('matchas');
            }
        } catch (e) {
            console.error('Migration error', e);
        }
    }
}

let currentImageData = null;

// DOM Elements
const greetingText = document.getElementById('greetingText');
const themeToggleBtn = document.getElementById('themeToggleBtn');
const statTotal = document.getElementById('statTotal');
const statRating = document.getElementById('statRating');
const statSpent = document.getElementById('statSpent');
const searchInput = document.getElementById('searchInput');
const filterSelect = document.getElementById('filterSelect');
const matchaList = document.getElementById('matchaList');
const openAddModalBtn = document.getElementById('openAddModalBtn');
const exportBtn = document.getElementById('exportBtn');
const importBtn = document.getElementById('importBtn');
const importFile = document.getElementById('importFile');

const matchaModal = document.getElementById('matchaModal');
const modalTitle = document.getElementById('modalTitle');
const matchaForm = document.getElementById('matchaForm');
const matchaId = document.getElementById('matchaId');
const editName = document.getElementById('editName');
const editCafe = document.getElementById('editCafe');
const editLocation = document.getElementById('editLocation');
const gpsBtn = document.getElementById('gpsBtn');
const checkFavorite = document.getElementById('checkFavorite');
const editRating = document.getElementById('editRating');
const ratingVal = document.getElementById('ratingVal');
const editPrice = document.getElementById('editPrice');
const editTags = document.getElementById('editTags');
const editNotes = document.getElementById('editNotes');
const customFileBtn = document.getElementById('customFileBtn');
const imageInput = document.getElementById('imageInput');
const imagePreview = document.getElementById('imagePreview');
const removePhotoBtn = document.getElementById('removePhotoBtn');
const closeModalBtn = document.getElementById('closeModalBtn');
const deleteModalBtn = document.getElementById('deleteModalBtn');

const fullImageModal = document.getElementById('fullImageModal');
const fullImageContent = document.getElementById('fullImageContent');
const closeFullImage = document.getElementById('closeFullImage');

// Init
greetingText.textContent = MESSAGES[Math.floor(Math.random() * MESSAGES.length)];
initTheme();

(async () => {
    await migrateFromLocalStorageIfNeeded();
    await render();
})();

// Theme
function initTheme() {
    const isDark = localStorage.getItem('isDark') === 'true';
    if (isDark) {
        document.documentElement.setAttribute('data-theme', 'dark');
        themeToggleBtn.textContent = '☀️';
    } else {
        document.documentElement.removeAttribute('data-theme');
        themeToggleBtn.textContent = '🌙';
    }
}

themeToggleBtn.addEventListener('click', () => {
    const isDark = document.documentElement.getAttribute('data-theme') === 'dark';
    if (isDark) {
        document.documentElement.removeAttribute('data-theme');
        localStorage.setItem('isDark', 'false');
        themeToggleBtn.textContent = '🌙';
    } else {
        document.documentElement.setAttribute('data-theme', 'dark');
        localStorage.setItem('isDark', 'true');
        themeToggleBtn.textContent = '☀️';
    }
});

// Rating slider
editRating.addEventListener('input', (e) => {
    ratingVal.textContent = e.target.value;
});

// Modal Open/Close
openAddModalBtn.addEventListener('click', () => {
    matchaForm.reset();
    matchaId.value = '';
    modalTitle.textContent = '🍵 Add Matcha';
    ratingVal.textContent = '5';
    imagePreview.style.display = 'none';
    removePhotoBtn.style.display = 'none';
    currentImageData = null;
    deleteModalBtn.style.display = 'none';
    matchaModal.style.display = 'flex';
});

closeModalBtn.addEventListener('click', () => {
    matchaModal.style.display = 'none';
});

// Custom File Button
customFileBtn.addEventListener('click', () => {
    imageInput.click();
});

// Remove Photo Button
removePhotoBtn.addEventListener('click', () => {
    currentImageData = null;
    imagePreview.src = '';
    imagePreview.style.display = 'none';
    removePhotoBtn.style.display = 'none';
    imageInput.value = '';
});

// Image Input with Compression
imageInput.addEventListener('change', (e) => {
    const file = e.target.files[0];
    if (file) {
        const reader = new FileReader();
        reader.onload = (event) => {
            const img = new Image();
            img.onload = () => {
                const canvas = document.createElement('canvas');
                const MAX_WIDTH = 800;
                const MAX_HEIGHT = 800;
                let width = img.width;
                let height = img.height;

                if (width > height) {
                    if (width > MAX_WIDTH) {
                        height *= MAX_WIDTH / width;
                        width = MAX_WIDTH;
                    }
                } else {
                    if (height > MAX_HEIGHT) {
                        width *= MAX_HEIGHT / height;
                        height = MAX_HEIGHT;
                    }
                }

                canvas.width = width;
                canvas.height = height;
                const ctx = canvas.getContext('2d');
                ctx.drawImage(img, 0, 0, width, height);

                currentImageData = canvas.toDataURL('image/jpeg', 0.7);
                imagePreview.src = currentImageData;
                imagePreview.style.display = 'block';
                removePhotoBtn.style.display = 'block';
            };
            img.src = event.target.result;
        };
        reader.readAsDataURL(file);
    }
});

// GPS Location
gpsBtn.addEventListener('click', () => {
    if (navigator.geolocation) {
        editLocation.value = "📍 Finding location...";
        navigator.geolocation.getCurrentPosition(
            async (position) => {
                const lat = position.coords.latitude;
                const lon = position.coords.longitude;
                try {
                    const response = await fetch(`https://nominatim.openstreetmap.org/reverse?format=json&lat=${lat}&lon=${lon}`);
                    const data = await response.json();
                    if (data && data.address) {
                        const city = data.address.city || data.address.town || data.address.village || data.address.county || '';
                        const country = data.address.country || '';
                        let loc = city;
                        if (country) loc += (loc ? ', ' : '') + country;
                        editLocation.value = loc || `${lat.toFixed(4)}, ${lon.toFixed(4)}`;
                    } else {
                        editLocation.value = `${lat.toFixed(4)}, ${lon.toFixed(4)}`;
                    }
                } catch (e) {
                    editLocation.value = `${lat.toFixed(4)}, ${lon.toFixed(4)}`;
                }
            },
            () => {
                alert('Unable to retrieve location. Please check GPS permissions.');
                editLocation.value = '';
            },
            { timeout: 10000, enableHighAccuracy: true }
        );
    } else {
        alert('Geolocation is not supported by this browser');
    }
});

// Form Submit (Save)
matchaForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = matchaId.value;
    const matchaData = {
        id: id || 'id_' + Date.now(),
        name: editName.value,
        cafe: editCafe.value,
        location: editLocation.value,
        favorite: checkFavorite.checked,
        rating: parseFloat(editRating.value),
        price: parseFloat(editPrice.value) || 0,
        tags: editTags.value,
        notes: editNotes.value,
        imagePath: currentImageData,
        date: Date.now()
    };

    if (id) {
        const matchas = await getAllMatchas();
        const existing = matchas.find(m => m.id === id);
        if (existing) {
            matchaData.date = existing.date; // retain original date
        }
    }

    await saveMatcha(matchaData);
    await render();
    matchaModal.style.display = 'none';
});

// Delete
deleteModalBtn.addEventListener('click', async () => {
    const id = matchaId.value;
    if (id && confirm('Are you sure you want to delete this matcha?')) {
        await deleteMatcha(id);
        await render();
        matchaModal.style.display = 'none';
    }
});

// Export (Using Blob for reliable iOS Safari downloading)
exportBtn.addEventListener('click', async () => {
    const matchas = await getAllMatchas();
    if (matchas.length === 0) {
        alert('No matcha entries to export yet!');
        return;
    }
    const dataStr = JSON.stringify(matchas, null, 2);
    const blob = new Blob([dataStr], { type: 'application/json' });
    const url = URL.createObjectURL(blob);

    const downloadAnchor = document.createElement('a');
    downloadAnchor.href = url;
    downloadAnchor.download = "matcha_journal_backup.json";
    document.body.appendChild(downloadAnchor);
    downloadAnchor.click();
    document.body.removeChild(downloadAnchor);
    URL.revokeObjectURL(url);
});

// Import
importBtn.addEventListener('click', () => importFile.click());

importFile.addEventListener('change', (e) => {
    const file = e.target.files[0];
    if (file) {
        const reader = new FileReader();
        reader.onload = async (event) => {
            try {
                const imported = JSON.parse(event.target.result);
                if (Array.isArray(imported)) {
                    for (const m of imported) {
                        await saveMatcha(m);
                    }
                    await render();
                    alert(`Successfully imported ${imported.length} entries!`);
                } else {
                    alert('Invalid backup file format.');
                }
            } catch (err) {
                alert('Invalid backup file');
                console.error(err);
            }
            importFile.value = '';
        };
        reader.readAsText(file);
    }
});

// Search & Filter
searchInput.addEventListener('input', render);
filterSelect.addEventListener('change', render);

async function render() {
    const matchas = await getAllMatchas();
    const query = searchInput.value.toLowerCase();
    const filter = filterSelect.value;

    let filtered = matchas.filter(m => {
        const matchesQuery = m.name.toLowerCase().includes(query) ||
            m.cafe.toLowerCase().includes(query) ||
            (m.location && m.location.toLowerCase().includes(query)) ||
            (m.tags && m.tags.toLowerCase().includes(query));

        if (!matchesQuery) return false;
        if (filter === 'favorites' && !m.favorite) return false;
        return true;
    });

    if (filter === 'rating') {
        filtered.sort((a, b) => b.rating - a.rating);
    } else if (filter === 'price') {
        filtered.sort((a, b) => a.price - b.price);
    } else if (filter === 'date') {
        filtered.sort((a, b) => b.date - a.date);
    }

    // Stats
    const total = matchas.length;
    const sumRating = matchas.reduce((acc, m) => acc + m.rating, 0);
    const avgRating = total > 0 ? (sumRating / total).toFixed(1) : '0.0';
    const totalSpend = matchas.reduce((acc, m) => acc + m.price, 0).toFixed(2);

    statTotal.textContent = total;
    statRating.textContent = avgRating;
    statSpent.textContent = `€${totalSpend}`;

    // List
    matchaList.innerHTML = '';
    if (filtered.length === 0) {
        matchaList.innerHTML = '<p style="text-align: center; color: #6D6257; margin-top: 20px;">No matcha entries found. Add your first cup!</p>';
        return;
    }

    filtered.forEach(m => {
        const card = document.createElement('div');
        card.className = 'matcha-card';
        card.innerHTML = `
            ${m.imagePath ? `<img src="${m.imagePath}" class="card-thumbnail" alt="Thumbnail">` : ''}
            <div class="card-info">
                <div class="card-title-row">
                    <span class="card-name">🍵 ${m.name}</span>
                    ${m.favorite ? '<span>❤️</span>' : ''}
                </div>
                <div class="card-cafe">☕ ${m.cafe}</div>
                ${m.location ? `<div class="card-location">📍 ${m.location}</div>` : ''}
                ${m.tags ? `<div class="card-tags">🏷️ ${m.tags}</div>` : ''}
                <div class="card-footer">
                    <span class="card-rating">⭐ ${m.rating}</span>
                    <span class="card-price">€${m.price.toFixed(2)}</span>
                </div>
            </div>
        `;

        card.addEventListener('click', () => {
            matchaId.value = m.id;
            editName.value = m.name;
            editCafe.value = m.cafe;
            editLocation.value = m.location || '';
            checkFavorite.checked = !!m.favorite;
            editRating.value = m.rating;
            ratingVal.textContent = m.rating;
            editPrice.value = m.price;
            editTags.value = m.tags || '';
            editNotes.value = m.notes || '';
            if (m.imagePath) {
                currentImageData = m.imagePath;
                imagePreview.src = m.imagePath;
                imagePreview.style.display = 'block';
                removePhotoBtn.style.display = 'block';
            } else {
                currentImageData = null;
                imagePreview.style.display = 'none';
                removePhotoBtn.style.display = 'none';
            }
            modalTitle.textContent = '🍵 Edit Matcha';
            deleteModalBtn.style.display = 'block';
            matchaModal.style.display = 'flex';
        });

        matchaList.appendChild(card);
    });
}

// Full image modal
closeFullImage.addEventListener('click', () => {
    fullImageModal.style.display = 'none';
});
