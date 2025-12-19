SUMMARY = "Beehive MQTT Visualizer"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

# 1. Add the service file to the source list
SRC_URI = "file://index.html \
           file://mqtt_bridge.py \
           file://beehive-bridge.service"

S = "${WORKDIR}"

# 2. Inherit the systemd class
inherit systemd

# 3. Configure systemd variables
SYSTEMD_SERVICE:${PN} = "beehive-bridge.service"
SYSTEMD_AUTO_ENABLE = "enable"

do_install() {
    # Install web files
    install -d ${D}/usr/share/nginx/html
    install -m 0644 index.html ${D}/usr/share/nginx/html/

    # Install the bridge script
    install -d ${D}/usr/bin
    install -m 0755 mqtt_bridge.py ${D}/usr/bin/

    # Install the systemd service file
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${WORKDIR}/beehive-bridge.service ${D}${systemd_system_unitdir}
}

RDEPENDS:${PN} = "python3-paho-mqtt python3-json python3-core"

# Tell Yocto that everything inside /usr/share/nginx belongs to this package
FILES:${PN} += "/usr/share/nginx/html/*"
FILES:${PN} += "/usr/bin/mqtt_bridge.py"
