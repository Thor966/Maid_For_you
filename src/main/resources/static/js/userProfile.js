/***************************
**************************
	user_profile js
**************************	
**************************	*/

function handleImageUpload(input) {
	if (input.files && input.files[0]) {
		const reader = new FileReader();
		reader.onload = function(e) {
			document.getElementById('profileImage').src = e.target.result;
		};
		reader.readAsDataURL(input.files[0]);
		document.getElementById('imageUploadForm').submit();
	}
}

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
	my_bookigs_profile js
**************************	
**************************	*/

function handleImageUpload(input) {
	if (input.files && input.files[0]) {
		const reader = new FileReader();
		reader.onload = function(e) {
			document.getElementById('profileImage').src = e.target.result;
		};
		reader.readAsDataURL(input.files[0]);
		document.getElementById('imageUploadForm').submit();
	}
}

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
	user_feedback_profile js
**************************	
**************************	*/


function handleImageUpload(input) {
	if (input.files && input.files[0]) {
		const reader = new FileReader();
		reader.onload = function(e) {
			document.getElementById('profileImage').src = e.target.result;
		};
		reader.readAsDataURL(input.files[0]);
		document.getElementById('imageUploadForm').submit();
	}
}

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
	user_settings_profile js
**************************	
**************************	*/


function handleImageUpload(input) {
	if (input.files && input.files[0]) {
		const reader = new FileReader();
		reader.onload = function(e) {
			document.getElementById('profileImage').src = e.target.result;
		};
		reader.readAsDataURL(input.files[0]);
		document.getElementById('imageUploadForm').submit();
	}
}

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
	invoice js
**************************	
**************************	*/

document.getElementById("downloadInvoiceBtn").addEventListener("click", function () {
           window.print(); // Opens print dialog -> user can save as PDF
       });