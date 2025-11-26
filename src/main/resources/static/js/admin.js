/***************************
**************************
	admin_dashboard js
**************************	
**************************	*/


document.addEventListener("DOMContentLoaded", function() {
	const successToastEl = document.getElementById('successToast');
	const errorToastEl = document.getElementById('errorToast');

	if (successToastEl) {
		const toast = new bootstrap.Toast(successToastEl, {
			delay: 4000,
			autohide: true
		});
		toast.show();
	}

	if (errorToastEl) {
		const toast = new bootstrap.Toast(errorToastEl, {
			delay: 3000,
			autohide: true
		});
		toast.show();
	}
});



/***************************
**************************
	manage_bookings js
**************************	
**************************	*/

document.getElementById('userphno')
	.addEventListener(
		'input',
		function() {
			this.value = this.value.replace(/\D/g, '')
				.substring(0, 10);
		});

document.addEventListener("DOMContentLoaded", function() {
	const successToastEl = document.getElementById('successToast');
	const errorToastEl = document.getElementById('errorToast');

	if (successToastEl) {
		const toast = new bootstrap.Toast(successToastEl, {
			delay: 4000,
			autohide: true
		});
		toast.show();
	}

	if (errorToastEl) {
		const toast = new bootstrap.Toast(errorToastEl, {
			delay: 3000,
			autohide: true
		});
		toast.show();
	}
});


/***************************
**************************
	manage_maids js
**************************	
**************************	*/




document.addEventListener("DOMContentLoaded", function() {
	const successToastEl = document.getElementById('successToast');
	const errorToastEl = document.getElementById('errorToast');

	if (successToastEl) {
		const toast = new bootstrap.Toast(successToastEl, {
			delay: 4000,
			autohide: true
		});
		toast.show();
	}

	if (errorToastEl) {
		const toast = new bootstrap.Toast(errorToastEl, {
			delay: 3000,
			autohide: true
		});
		toast.show();
	}
});


// Show / Hide Password
function togglePassword(fieldId, iconElement) {
	const field = document.getElementById(fieldId);
	const isPassword = field.type === "password";
	field.type = isPassword ? "text" : "password";
	iconElement.classList.toggle("bi-eye");
	iconElement.classList.toggle("bi-eye-slash");
}





/***************************
**************************
	manage_payments js
**************************	
**************************	*/



document.addEventListener("DOMContentLoaded", function() {
	const successToastEl = document.getElementById('successToast');
	const errorToastEl = document.getElementById('errorToast');

	if (successToastEl) {
		const toast = new bootstrap.Toast(successToastEl, {
			delay: 4000,
			autohide: true
		});
		toast.show();
	}

	if (errorToastEl) {
		const toast = new bootstrap.Toast(errorToastEl, {
			delay: 3000,
			autohide: true
		});
		toast.show();
	}
});



/***************************
**************************
	manage_users js
**************************	
**************************	*/


document.addEventListener("DOMContentLoaded", function() {
	const successToastEl = document.getElementById('successToast');
	const errorToastEl = document.getElementById('errorToast');

	if (successToastEl) {
		const toast = new bootstrap.Toast(successToastEl, {
			delay: 4000,
			autohide: true
		});
		toast.show();
	}

	if (errorToastEl) {
		const toast = new bootstrap.Toast(errorToastEl, {
			delay: 3000,
			autohide: true
		});
		toast.show();
	}
});

// Show / Hide Password
function togglePassword(fieldId, iconElement) {
	const field = document.getElementById(fieldId);
	const isPassword = field.type === "password";
	field.type = isPassword ? "text" : "password";
	iconElement.classList.toggle("bi-eye");
	iconElement.classList.toggle("bi-eye-slash");
}




/***************************
**************************
	settings js
**************************	
**************************	*/



const switches = document.querySelectorAll('.notif-switch');
    switches.forEach(sw => {
        const setColor = () => {
            if (sw.checked) {
                sw.style.backgroundColor = '#ffcc00';  // Yellow when ON
                sw.style.borderColor = '#ffcc00';
            } else {
                sw.style.backgroundColor = '';        // Default gray when OFF
                sw.style.borderColor = '';
            }
        };
        sw.addEventListener('change', setColor);
        setColor(); // Initialize on page load
    });
    
 // Show / Hide Password
    function togglePassword(fieldId, iconElement) {
      const field = document.getElementById(fieldId);
      const isPassword = field.type === "password";
      field.type = isPassword ? "text" : "password";
      iconElement.classList.toggle("bi-eye");
      iconElement.classList.toggle("bi-eye-slash");
    }
 
 
    document.addEventListener("DOMContentLoaded", function() {
		const successToastEl = document.getElementById('successToast');
		const errorToastEl = document.getElementById('errorToast');

		if (successToastEl) {
			const toast = new bootstrap.Toast(successToastEl, {
				delay : 4000,
				autohide : true
			});
			toast.show();
		}

		if (errorToastEl) {
			const toast = new bootstrap.Toast(errorToastEl, {
				delay : 3000,
				autohide : true
			});
			toast.show();
		}
	});
 