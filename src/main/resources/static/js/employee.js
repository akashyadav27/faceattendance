console.log("employee.js loaded");

function addEmployee() {

  const codeEl = document.getElementById("empCode");
  const nameEl = document.getElementById("empName");
  const deptEl = document.getElementById("empDept");

  if (!codeEl || !nameEl || !deptEl) {
    alert("Input elements not found");
    return;
  }

  if (!codeEl.value || !nameEl.value || !deptEl.value) {
    alert("All fields are required");
    return;
  }

  const data = {
    employeeCode: codeEl.value,
    name: nameEl.value,
    department: deptEl.value
  };

  fetch("/api/employees", {   // 👈 IMPORTANT (relative URL)
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data)
  })
  .then(res => {
    if (!res.ok) throw new Error("Failed to add employee");
    return res.json();
  })
  .then(() => {
    alert("Employee added successfully");
    codeEl.value = "";
    nameEl.value = "";
    deptEl.value = "";
  })
  .catch(err => {
    console.error(err);
    alert("Error adding employee");
  });
}