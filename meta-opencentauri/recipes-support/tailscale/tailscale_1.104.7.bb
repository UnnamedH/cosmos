SUMMARY = "Tailscale VPN client (prebuilt static binaries)"
DESCRIPTION = "Installs the official statically linked Tailscale 32-bit ARM release and a sysvinit service. Run 'tailscale up' once over SSH to log in."
HOMEPAGE = "https://tailscale.com"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/BSD-3-Clause;md5=550794465ba0ec5312d6919e203a55f9"

COMPATIBLE_HOST = "arm.*-linux.*"

SRC_URI = " \
    https://pkgs.tailscale.com/stable/tailscale_${PV}_arm.tgz;name=ts \
    file://tailscale-init-d \
"
SRC_URI[ts.sha256sum] = "1c753fef45d497491081db37552b7a2a42c7932292743bf6936cb1a42b6bceb0"

S = "${UNPACKDIR}/tailscale_${PV}_arm"

inherit update-rc.d

INITSCRIPT_NAME = "tailscale"
INITSCRIPT_PARAMS = "defaults 98 3"

# Prebuilt Go binaries: do not strip / split debug info, they are static
INHIBIT_PACKAGE_STRIP = "1"
INHIBIT_PACKAGE_DEBUG_SPLIT = "1"
INSANE_SKIP:${PN} += "already-stripped ldflags arch"

do_configure[noexec] = "1"
do_compile[noexec] = "1"

do_install() {
    install -d ${D}${bindir} ${D}${sbindir}
    install -m 0755 ${S}/tailscale ${D}${bindir}/tailscale
    install -m 0755 ${S}/tailscaled ${D}${sbindir}/tailscaled

    install -d ${D}${sysconfdir}/init.d
    install -m 0755 ${UNPACKDIR}/tailscale-init-d ${D}${sysconfdir}/init.d/tailscale
}

FILES:${PN} = " \
    ${bindir}/tailscale \
    ${sbindir}/tailscaled \
    ${sysconfdir}/init.d/tailscale \
"

# Needs the tun module (autoloaded by the init script) and iptables/nft for subnet routing
RDEPENDS:${PN} = "kernel-module-tun iproute2 ca-certificates"
