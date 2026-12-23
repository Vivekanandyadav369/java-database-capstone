

// 1. RENDER FOOTER


function renderFooter() {

  // Get the footer container
  const footer = document.getElementById("footer");

  // Stop if the current page has no footer container
  if (!footer) {
    return;
  }

  // 2. INJECT FOOTER HTML

  footer.innerHTML = `
        <footer class="footer">

            <div class="footer-container">

                <!-- Branding and Copyright -->
                <div class="footer-logo">

                    <img
                        src="/assets/images/logo/logo.png"
                        alt="Hospital CMS Logo"
                    >

                    <p>
                        &copy; Copyright 2025.
                        All Rights Reserved by Hospital CMS.
                    </p>

                </div>

                <!-- Footer Navigation Links -->
                <div class="footer-links">

                    <!-- Company -->
                    <div class="footer-column">
                        <h4>Company</h4>

                        <a href="#">About</a>
                        <a href="#">Careers</a>
                        <a href="#">Press</a>
                    </div>

                    <!-- Support -->
                    <div class="footer-column">
                        <h4>Support</h4>

                        <a href="#">Account</a>
                        <a href="#">Help Center</a>
                        <a href="#">Contact Us</a>
                    </div>

                    <!-- Legals -->
                    <div class="footer-column">
                        <h4>Legals</h4>

                        <a href="#">Terms &amp; Conditions</a>
                        <a href="#">Privacy Policy</a>
                        <a href="#">Licensing</a>
                    </div>

                </div>

            </div>

        </footer>
    `;
}


// 3. INITIALIZE FOOTER


renderFooter();


// Make the function globally accessible
window.renderFooter = renderFooter;
