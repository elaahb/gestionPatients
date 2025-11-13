document.getElementById('loadPatients').addEventListener('click', async () => {
    const response = await fetch('/api/patients');
    const patients = await response.json();
    const tableBody = document.querySelector('#patientsTable tbody');
    tableBody.innerHTML = ''; // Vide le tableau avant de le remplir

    patients.forEach(patient => {
        const row = tableBody.insertRow();
        row.insertCell(0).textContent = patient.codeP;
        row.insertCell(1).textContent = patient.nom;
        row.insertCell(2).textContent = patient.prenom;
    });
});