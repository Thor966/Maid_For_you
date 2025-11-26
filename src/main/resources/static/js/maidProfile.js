/***************************
**************************
	maid_profile js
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

function loadTranslator() {
	if (!window.googleTranslateLoaded) {
		window.googleTranslateLoaded = true;
		var script = document.createElement('script');
		script.src = "https://translate.google.com/translate_a/element.js?cb=googleTranslateElementInit";
		document.body.appendChild(script);
	}
	document.getElementById('google_translate_container').style.display = "block";
}

function googleTranslateElementInit() {
	new google.translate.TranslateElement({
		pageLanguage: 'en',
		includedLanguages: 'en,hi,mr'
	}, 'google_translate_element');
}

function closeTranslate() {
	document.getElementById('google_translate_container').style.display = 'none';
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
	maid_profile_booking js
**************************	
**************************	*/


function handleImageUpload(input) {
	if (input.files && input.files[0]) {
		const reader = new FileReader();
		reader.onload = function(e) {
			// Preview image immediately
			document.getElementById('profileImage').src = e.target.result;
		};
		reader.readAsDataURL(input.files[0]);

		// Auto-submit form to backend
		document.getElementById('imageUploadForm').submit();
	}
}

function loadTranslator() {
	if (!window.googleTranslateLoaded) {
		window.googleTranslateLoaded = true;

		var script = document.createElement('script');
		script.src = "https://translate.google.com/translate_a/element.js?cb=googleTranslateElementInit";
		document.body.appendChild(script);
	}

	document.getElementById('google_translate_container').style.display = "block";
}

function googleTranslateElementInit() {
	new google.translate.TranslateElement({
		pageLanguage: 'en',
		includedLanguages: 'en,hi,mr'
	}, 'google_translate_element');
}

function closeTranslate() {
	document.getElementById('google_translate_container').style.display = 'none';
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
	maid_profile_earnings js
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

function loadTranslator() {
	if (!window.googleTranslateLoaded) {
		window.googleTranslateLoaded = true;
		var script = document.createElement('script');
		script.src = "https://translate.google.com/translate_a/element.js?cb=googleTranslateElementInit";
		document.body.appendChild(script);
	}
	document.getElementById('google_translate_container').style.display = "block";
}

function googleTranslateElementInit() {
	new google.translate.TranslateElement({
		pageLanguage: 'en',
		includedLanguages: 'en,hi,mr'
	}, 'google_translate_element');
}

function closeTranslate() {
	document.getElementById('google_translate_container').style.display = 'none';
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
	maid_profile_reviews js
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

function loadTranslator() {
    if (!window.googleTranslateLoaded) {
        window.googleTranslateLoaded = true;
        var script = document.createElement('script');
        script.src = "https://translate.google.com/translate_a/element.js?cb=googleTranslateElementInit";
        document.body.appendChild(script);
    }
    document.getElementById('google_translate_container').style.display = "block";
}

function googleTranslateElementInit() {
    new google.translate.TranslateElement({
        pageLanguage: 'en',
        includedLanguages: 'en,hi,mr'
    }, 'google_translate_element');
}

function closeTranslate() {
    document.getElementById('google_translate_container').style.display = 'none';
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




/***************************
**************************
	maid_profile_settings js
**************************	
**************************	*/


function togglePassword(fieldId, iconElement) {
    const field = document.getElementById(fieldId);
    const isPassword = field.type === "password";
    field.type = isPassword ? "text" : "password";
    iconElement.classList.toggle("bi-eye");
    iconElement.classList.toggle("bi-eye-slash");
  }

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

  function loadTranslator() {
    if (!window.googleTranslateLoaded) {
      window.googleTranslateLoaded = true;
      var script = document.createElement('script');
      script.src = "https://translate.google.com/translate_a/element.js?cb=googleTranslateElementInit";
      document.body.appendChild(script);
    }
    document.getElementById('google_translate_container').style.display = "block";
  }

  function googleTranslateElementInit() {
    new google.translate.TranslateElement({
      pageLanguage: 'en',
      includedLanguages: 'en,hi,mr'
    }, 'google_translate_element');
  }

  function closeTranslate() {
    document.getElementById('google_translate_container').style.display = 'none';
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
