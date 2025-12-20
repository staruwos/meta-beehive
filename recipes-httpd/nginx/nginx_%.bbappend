# meta-beehive/recipes-httpd/nginx/nginx_%.bbappend

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

# Add index.html to the source list
SRC_URI += "file://index.html"

do_install:append() {
    # Overwrite the default nginx index.html with ours
    install -m 0644 ${WORKDIR}/index.html ${D}/var/www/localhost/html/index.html
}
