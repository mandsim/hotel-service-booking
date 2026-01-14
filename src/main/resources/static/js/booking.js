// Установить минимальную дату для полей дат
document.addEventListener('DOMContentLoaded', function() {
    const today = new Date().toISOString().split('T')[0];
    const checkInInput = document.getElementById('checkInDate');
    const checkOutInput = document.getElementById('checkOutDate');
    
    if (checkInInput) {
        checkInInput.setAttribute('min', today);
        checkInInput.addEventListener('change', function() {
            if (checkOutInput) {
                const checkInDate = new Date(this.value);
                checkInDate.setDate(checkInDate.getDate() + 1);
                checkOutInput.setAttribute('min', checkInDate.toISOString().split('T')[0]);
            }
        });
    }
    
    if (checkOutInput) {
        checkOutInput.setAttribute('min', today);
    }
});