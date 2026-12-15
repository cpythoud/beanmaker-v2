package org.beanmaker.v2.util;

import java.io.File;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Determines the MIME type of a file from its extension, using a built-in table of extensions (derived from the
 * {@code mime.types} file of Linux distributions). The lookup is case-insensitive: {@code REPORT.PDF} is
 * {@code application/pdf}. Files without an extension, or with an unknown extension, are
 * {@code application/octet-stream}.
 * <p>
 * Unlike {@link java.nio.file.Files#probeContentType(java.nio.file.Path)}, the result does not depend on the
 * platform.
 */
public final class MimeTypes {

    private static final String DEFAULT_TYPE = "application/octet-stream";

    private static final Map<String, String> MIME_TYPE_MAP;

    private MimeTypes() { }

    /**
     * Returns the MIME type of a file, from its extension.
     * @param file whose type is requested (the file does not need to exist).
     * @return the MIME type of the file.
     */
    public static String getType(final File file) {
        return getType(file, MIME_TYPE_MAP);
    }

    /**
     * Returns the MIME type of a file, from its extension, using a custom table.
     * @param file whose type is requested (the file does not need to exist).
     * @param typeMap a map of lowercase extensions (without dot) to MIME types, for example a modified
     *                {@link #getTypeMapCopy()}.
     * @return the MIME type of the file.
     */
    public static String getType(final File file, final Map<String, String> typeMap) {
        return getType(file.getName(), typeMap);
    }

    /**
     * Returns the MIME type of a file, from its extension.
     * @param filename name of the file whose type is requested.
     * @return the MIME type of the file.
     */
    public static String getType(final String filename) {
        return getType(filename, MIME_TYPE_MAP);
    }

    /**
     * Returns the MIME type of a file, from its extension, using a custom table.
     * @param filename name of the file whose type is requested.
     * @param typeMap a map of lowercase extensions (without dot) to MIME types, for example a modified
     *                {@link #getTypeMapCopy()}.
     * @return the MIME type of the file.
     */
    public static String getType(final String filename, final Map<String, String> typeMap) {
        if (!Files.hasExtension(filename))
            return DEFAULT_TYPE;

        return typeMap.getOrDefault(Files.getExtension(filename).toLowerCase(Locale.ROOT), DEFAULT_TYPE);
    }

    /**
     * Returns a copy of the built-in table, to be modified and passed to {@link #getType(String, Map)}.
     * @return a new modifiable map of lowercase extensions (without dot) to MIME types.
     */
    public static HashMap<String, String> getTypeMapCopy() {
        return new HashMap<>(MIME_TYPE_MAP);
    }

    static {
        MIME_TYPE_MAP = new HashMap<>();

        // Code below copied from output of get_mime_types.groovy script
        MIME_TYPE_MAP.put("ez", "application/andrew-inset");
        MIME_TYPE_MAP.put("anx", "application/annodex");
        MIME_TYPE_MAP.put("atom", "application/atom+xml");
        MIME_TYPE_MAP.put("atomcat", "application/atomcat+xml");
        MIME_TYPE_MAP.put("atomsrv", "application/atomserv+xml");
        MIME_TYPE_MAP.put("lin", "application/bbolin");
        MIME_TYPE_MAP.put("cu", "application/cu-seeme");
        MIME_TYPE_MAP.put("davmount", "application/davmount+xml");
        MIME_TYPE_MAP.put("dcm", "application/dicom");
        MIME_TYPE_MAP.put("tsp", "application/dsptype");
        MIME_TYPE_MAP.put("es", "application/ecmascript");
        MIME_TYPE_MAP.put("otf", "application/font-sfnt");
        MIME_TYPE_MAP.put("ttf", "application/font-sfnt");
        MIME_TYPE_MAP.put("pfr", "application/font-tdpfr");
        MIME_TYPE_MAP.put("woff", "application/font-woff");
        MIME_TYPE_MAP.put("spl", "application/futuresplash");
        MIME_TYPE_MAP.put("gz", "application/gzip");
        MIME_TYPE_MAP.put("hta", "application/hta");
        MIME_TYPE_MAP.put("jar", "application/java-archive");
        MIME_TYPE_MAP.put("ser", "application/java-serialized-object");
        MIME_TYPE_MAP.put("class", "application/java-vm");
        MIME_TYPE_MAP.put("js", "application/javascript");
        MIME_TYPE_MAP.put("json", "application/json");
        MIME_TYPE_MAP.put("m3g", "application/m3g");
        MIME_TYPE_MAP.put("hqx", "application/mac-binhex40");
        MIME_TYPE_MAP.put("cpt", "application/mac-compactpro");
        MIME_TYPE_MAP.put("nb", "application/mathematica");
        MIME_TYPE_MAP.put("nbp", "application/mathematica");
        MIME_TYPE_MAP.put("mbox", "application/mbox");
        MIME_TYPE_MAP.put("mdb", "application/msaccess");
        MIME_TYPE_MAP.put("doc", "application/msword");
        MIME_TYPE_MAP.put("dot", "application/msword");
        MIME_TYPE_MAP.put("mxf", "application/mxf");
        MIME_TYPE_MAP.put("bin", "application/octet-stream");
        MIME_TYPE_MAP.put("deploy", "application/octet-stream");
        MIME_TYPE_MAP.put("msu", "application/octet-stream");
        MIME_TYPE_MAP.put("msp", "application/octet-stream");
        MIME_TYPE_MAP.put("oda", "application/oda");
        MIME_TYPE_MAP.put("opf", "application/oebps-package+xml");
        MIME_TYPE_MAP.put("ogx", "application/ogg");
        MIME_TYPE_MAP.put("one", "application/onenote");
        MIME_TYPE_MAP.put("onetoc2", "application/onenote");
        MIME_TYPE_MAP.put("onetmp", "application/onenote");
        MIME_TYPE_MAP.put("onepkg", "application/onenote");
        MIME_TYPE_MAP.put("pdf", "application/pdf");
        MIME_TYPE_MAP.put("pgp", "application/pgp-encrypted");
        MIME_TYPE_MAP.put("key", "application/pgp-keys");
        MIME_TYPE_MAP.put("sig", "application/pgp-signature");
        MIME_TYPE_MAP.put("prf", "application/pics-rules");
        MIME_TYPE_MAP.put("ps", "application/postscript");
        MIME_TYPE_MAP.put("ai", "application/postscript");
        MIME_TYPE_MAP.put("eps", "application/postscript");
        MIME_TYPE_MAP.put("epsi", "application/postscript");
        MIME_TYPE_MAP.put("epsf", "application/postscript");
        MIME_TYPE_MAP.put("eps2", "application/postscript");
        MIME_TYPE_MAP.put("eps3", "application/postscript");
        MIME_TYPE_MAP.put("rar", "application/rar");
        MIME_TYPE_MAP.put("rdf", "application/rdf+xml");
        MIME_TYPE_MAP.put("rtf", "application/rtf");
        MIME_TYPE_MAP.put("stl", "application/sla");
        MIME_TYPE_MAP.put("smi", "application/smil+xml");
        MIME_TYPE_MAP.put("smil", "application/smil+xml");
        MIME_TYPE_MAP.put("xhtml", "application/xhtml+xml");
        MIME_TYPE_MAP.put("xht", "application/xhtml+xml");
        MIME_TYPE_MAP.put("xml", "application/xml");
        MIME_TYPE_MAP.put("xsd", "application/xml");
        MIME_TYPE_MAP.put("xsl", "application/xslt+xml");
        MIME_TYPE_MAP.put("xslt", "application/xslt+xml");
        MIME_TYPE_MAP.put("xspf", "application/xspf+xml");
        MIME_TYPE_MAP.put("zip", "application/zip");
        MIME_TYPE_MAP.put("apk", "application/vnd.android.package-archive");
        MIME_TYPE_MAP.put("cdy", "application/vnd.cinderella");
        MIME_TYPE_MAP.put("deb", "application/vnd.debian.binary-package");
        MIME_TYPE_MAP.put("ddeb", "application/vnd.debian.binary-package");
        MIME_TYPE_MAP.put("udeb", "application/vnd.debian.binary-package");
        MIME_TYPE_MAP.put("sfd", "application/vnd.font-fontforge-sfd");
        MIME_TYPE_MAP.put("kml", "application/vnd.google-earth.kml+xml");
        MIME_TYPE_MAP.put("kmz", "application/vnd.google-earth.kmz");
        MIME_TYPE_MAP.put("xul", "application/vnd.mozilla.xul+xml");
        MIME_TYPE_MAP.put("xls", "application/vnd.ms-excel");
        MIME_TYPE_MAP.put("xlb", "application/vnd.ms-excel");
        MIME_TYPE_MAP.put("xlt", "application/vnd.ms-excel");
        MIME_TYPE_MAP.put("xlam", "application/vnd.ms-excel.addin.macroEnabled.12");
        MIME_TYPE_MAP.put("xlsb", "application/vnd.ms-excel.sheet.binary.macroEnabled.12");
        MIME_TYPE_MAP.put("xlsm", "application/vnd.ms-excel.sheet.macroEnabled.12");
        MIME_TYPE_MAP.put("xltm", "application/vnd.ms-excel.template.macroEnabled.12");
        MIME_TYPE_MAP.put("eot", "application/vnd.ms-fontobject");
        MIME_TYPE_MAP.put("thmx", "application/vnd.ms-officetheme");
        MIME_TYPE_MAP.put("cat", "application/vnd.ms-pki.seccat");
        MIME_TYPE_MAP.put("ppt", "application/vnd.ms-powerpoint");
        MIME_TYPE_MAP.put("pps", "application/vnd.ms-powerpoint");
        MIME_TYPE_MAP.put("ppam", "application/vnd.ms-powerpoint.addin.macroEnabled.12");
        MIME_TYPE_MAP.put("pptm", "application/vnd.ms-powerpoint.presentation.macroEnabled.12");
        MIME_TYPE_MAP.put("sldm", "application/vnd.ms-powerpoint.slide.macroEnabled.12");
        MIME_TYPE_MAP.put("ppsm", "application/vnd.ms-powerpoint.slideshow.macroEnabled.12");
        MIME_TYPE_MAP.put("potm", "application/vnd.ms-powerpoint.template.macroEnabled.12");
        MIME_TYPE_MAP.put("docm", "application/vnd.ms-word.document.macroEnabled.12");
        MIME_TYPE_MAP.put("dotm", "application/vnd.ms-word.template.macroEnabled.12");
        MIME_TYPE_MAP.put("odc", "application/vnd.oasis.opendocument.chart");
        MIME_TYPE_MAP.put("odb", "application/vnd.oasis.opendocument.database");
        MIME_TYPE_MAP.put("odf", "application/vnd.oasis.opendocument.formula");
        MIME_TYPE_MAP.put("odg", "application/vnd.oasis.opendocument.graphics");
        MIME_TYPE_MAP.put("otg", "application/vnd.oasis.opendocument.graphics-template");
        MIME_TYPE_MAP.put("odi", "application/vnd.oasis.opendocument.image");
        MIME_TYPE_MAP.put("odp", "application/vnd.oasis.opendocument.presentation");
        MIME_TYPE_MAP.put("otp", "application/vnd.oasis.opendocument.presentation-template");
        MIME_TYPE_MAP.put("ods", "application/vnd.oasis.opendocument.spreadsheet");
        MIME_TYPE_MAP.put("ots", "application/vnd.oasis.opendocument.spreadsheet-template");
        MIME_TYPE_MAP.put("odt", "application/vnd.oasis.opendocument.text");
        MIME_TYPE_MAP.put("odm", "application/vnd.oasis.opendocument.text-master");
        MIME_TYPE_MAP.put("ott", "application/vnd.oasis.opendocument.text-template");
        MIME_TYPE_MAP.put("oth", "application/vnd.oasis.opendocument.text-web");
        MIME_TYPE_MAP.put("pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation");
        MIME_TYPE_MAP.put("sldx", "application/vnd.openxmlformats-officedocument.presentationml.slide");
        MIME_TYPE_MAP.put("ppsx", "application/vnd.openxmlformats-officedocument.presentationml.slideshow");
        MIME_TYPE_MAP.put("potx", "application/vnd.openxmlformats-officedocument.presentationml.template");
        MIME_TYPE_MAP.put("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        MIME_TYPE_MAP.put("xltx", "application/vnd.openxmlformats-officedocument.spreadsheetml.template");
        MIME_TYPE_MAP.put("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        MIME_TYPE_MAP.put("dotx", "application/vnd.openxmlformats-officedocument.wordprocessingml.template");
        MIME_TYPE_MAP.put("cod", "application/vnd.rim.cod");
        MIME_TYPE_MAP.put("mmf", "application/vnd.smaf");
        MIME_TYPE_MAP.put("sdc", "application/vnd.stardivision.calc");
        MIME_TYPE_MAP.put("sds", "application/vnd.stardivision.chart");
        MIME_TYPE_MAP.put("sda", "application/vnd.stardivision.draw");
        MIME_TYPE_MAP.put("sdd", "application/vnd.stardivision.impress");
        MIME_TYPE_MAP.put("sdf", "application/vnd.stardivision.math");
        MIME_TYPE_MAP.put("sdw", "application/vnd.stardivision.writer");
        MIME_TYPE_MAP.put("sgl", "application/vnd.stardivision.writer-global");
        MIME_TYPE_MAP.put("sxc", "application/vnd.sun.xml.calc");
        MIME_TYPE_MAP.put("stc", "application/vnd.sun.xml.calc.template");
        MIME_TYPE_MAP.put("sxd", "application/vnd.sun.xml.draw");
        MIME_TYPE_MAP.put("std", "application/vnd.sun.xml.draw.template");
        MIME_TYPE_MAP.put("sxi", "application/vnd.sun.xml.impress");
        MIME_TYPE_MAP.put("sti", "application/vnd.sun.xml.impress.template");
        MIME_TYPE_MAP.put("sxm", "application/vnd.sun.xml.math");
        MIME_TYPE_MAP.put("sxw", "application/vnd.sun.xml.writer");
        MIME_TYPE_MAP.put("sxg", "application/vnd.sun.xml.writer.global");
        MIME_TYPE_MAP.put("stw", "application/vnd.sun.xml.writer.template");
        MIME_TYPE_MAP.put("sis", "application/vnd.symbian.install");
        MIME_TYPE_MAP.put("cap", "application/vnd.tcpdump.pcap");
        MIME_TYPE_MAP.put("pcap", "application/vnd.tcpdump.pcap");
        MIME_TYPE_MAP.put("vsd", "application/vnd.visio");
        MIME_TYPE_MAP.put("vst", "application/vnd.visio");
        MIME_TYPE_MAP.put("vsw", "application/vnd.visio");
        MIME_TYPE_MAP.put("vss", "application/vnd.visio");
        MIME_TYPE_MAP.put("wbxml", "application/vnd.wap.wbxml");
        MIME_TYPE_MAP.put("wmlc", "application/vnd.wap.wmlc");
        MIME_TYPE_MAP.put("wmlsc", "application/vnd.wap.wmlscriptc");
        MIME_TYPE_MAP.put("wpd", "application/vnd.wordperfect");
        MIME_TYPE_MAP.put("wp5", "application/vnd.wordperfect5.1");
        MIME_TYPE_MAP.put("wk", "application/x-123");
        MIME_TYPE_MAP.put("7z", "application/x-7z-compressed");
        MIME_TYPE_MAP.put("abw", "application/x-abiword");
        MIME_TYPE_MAP.put("dmg", "application/x-apple-diskimage");
        MIME_TYPE_MAP.put("bcpio", "application/x-bcpio");
        MIME_TYPE_MAP.put("torrent", "application/x-bittorrent");
        MIME_TYPE_MAP.put("cab", "application/x-cab");
        MIME_TYPE_MAP.put("cbr", "application/x-cbr");
        MIME_TYPE_MAP.put("cbz", "application/x-cbz");
        MIME_TYPE_MAP.put("cdf", "application/x-cdf");
        MIME_TYPE_MAP.put("cda", "application/x-cdf");
        MIME_TYPE_MAP.put("vcd", "application/x-cdlink");
        MIME_TYPE_MAP.put("pgn", "application/x-chess-pgn");
        MIME_TYPE_MAP.put("mph", "application/x-comsol");
        MIME_TYPE_MAP.put("cpio", "application/x-cpio");
        MIME_TYPE_MAP.put("csh", "application/x-csh");
        MIME_TYPE_MAP.put("deb", "application/x-debian-package");
        MIME_TYPE_MAP.put("udeb", "application/x-debian-package");
        MIME_TYPE_MAP.put("dcr", "application/x-director");
        MIME_TYPE_MAP.put("dir", "application/x-director");
        MIME_TYPE_MAP.put("dxr", "application/x-director");
        MIME_TYPE_MAP.put("dms", "application/x-dms");
        MIME_TYPE_MAP.put("wad", "application/x-doom");
        MIME_TYPE_MAP.put("dvi", "application/x-dvi");
        MIME_TYPE_MAP.put("pfa", "application/x-font");
        MIME_TYPE_MAP.put("pfb", "application/x-font");
        MIME_TYPE_MAP.put("gsf", "application/x-font");
        MIME_TYPE_MAP.put("pcf", "application/x-font-pcf");
        MIME_TYPE_MAP.put("mm", "application/x-freemind");
        MIME_TYPE_MAP.put("spl", "application/x-futuresplash");
        MIME_TYPE_MAP.put("gan", "application/x-ganttproject");
        MIME_TYPE_MAP.put("gnumeric", "application/x-gnumeric");
        MIME_TYPE_MAP.put("sgf", "application/x-go-sgf");
        MIME_TYPE_MAP.put("gcf", "application/x-graphing-calculator");
        MIME_TYPE_MAP.put("gtar", "application/x-gtar");
        MIME_TYPE_MAP.put("tgz", "application/x-gtar-compressed");
        MIME_TYPE_MAP.put("taz", "application/x-gtar-compressed");
        MIME_TYPE_MAP.put("hdf", "application/x-hdf");
        MIME_TYPE_MAP.put("hwp", "application/x-hwp");
        MIME_TYPE_MAP.put("ica", "application/x-ica");
        MIME_TYPE_MAP.put("info", "application/x-info");
        MIME_TYPE_MAP.put("ins", "application/x-internet-signup");
        MIME_TYPE_MAP.put("isp", "application/x-internet-signup");
        MIME_TYPE_MAP.put("iii", "application/x-iphone");
        MIME_TYPE_MAP.put("iso", "application/x-iso9660-image");
        MIME_TYPE_MAP.put("jam", "application/x-jam");
        MIME_TYPE_MAP.put("jnlp", "application/x-java-jnlp-file");
        MIME_TYPE_MAP.put("jmz", "application/x-jmol");
        MIME_TYPE_MAP.put("chrt", "application/x-kchart");
        MIME_TYPE_MAP.put("kil", "application/x-killustrator");
        MIME_TYPE_MAP.put("skp", "application/x-koan");
        MIME_TYPE_MAP.put("skd", "application/x-koan");
        MIME_TYPE_MAP.put("skt", "application/x-koan");
        MIME_TYPE_MAP.put("skm", "application/x-koan");
        MIME_TYPE_MAP.put("kpr", "application/x-kpresenter");
        MIME_TYPE_MAP.put("kpt", "application/x-kpresenter");
        MIME_TYPE_MAP.put("ksp", "application/x-kspread");
        MIME_TYPE_MAP.put("kwd", "application/x-kword");
        MIME_TYPE_MAP.put("kwt", "application/x-kword");
        MIME_TYPE_MAP.put("latex", "application/x-latex");
        MIME_TYPE_MAP.put("lha", "application/x-lha");
        MIME_TYPE_MAP.put("lyx", "application/x-lyx");
        MIME_TYPE_MAP.put("lzh", "application/x-lzh");
        MIME_TYPE_MAP.put("lzx", "application/x-lzx");
        MIME_TYPE_MAP.put("frm", "application/x-maker");
        MIME_TYPE_MAP.put("maker", "application/x-maker");
        MIME_TYPE_MAP.put("frame", "application/x-maker");
        MIME_TYPE_MAP.put("fm", "application/x-maker");
        MIME_TYPE_MAP.put("fb", "application/x-maker");
        MIME_TYPE_MAP.put("book", "application/x-maker");
        MIME_TYPE_MAP.put("fbdoc", "application/x-maker");
        MIME_TYPE_MAP.put("mif", "application/x-mif");
        MIME_TYPE_MAP.put("m3u8", "application/x-mpegURL");
        MIME_TYPE_MAP.put("application", "application/x-ms-application");
        MIME_TYPE_MAP.put("manifest", "application/x-ms-manifest");
        MIME_TYPE_MAP.put("wmd", "application/x-ms-wmd");
        MIME_TYPE_MAP.put("wmz", "application/x-ms-wmz");
        MIME_TYPE_MAP.put("com", "application/x-msdos-program");
        MIME_TYPE_MAP.put("exe", "application/x-msdos-program");
        MIME_TYPE_MAP.put("bat", "application/x-msdos-program");
        MIME_TYPE_MAP.put("dll", "application/x-msdos-program");
        MIME_TYPE_MAP.put("msi", "application/x-msi");
        MIME_TYPE_MAP.put("nc", "application/x-netcdf");
        MIME_TYPE_MAP.put("pac", "application/x-ns-proxy-autoconfig");
        MIME_TYPE_MAP.put("nwc", "application/x-nwc");
        MIME_TYPE_MAP.put("o", "application/x-object");
        MIME_TYPE_MAP.put("oza", "application/x-oz-application");
        MIME_TYPE_MAP.put("p7r", "application/x-pkcs7-certreqresp");
        MIME_TYPE_MAP.put("crl", "application/x-pkcs7-crl");
        MIME_TYPE_MAP.put("pyc", "application/x-python-code");
        MIME_TYPE_MAP.put("pyo", "application/x-python-code");
        MIME_TYPE_MAP.put("qgs", "application/x-qgis");
        MIME_TYPE_MAP.put("shp", "application/x-qgis");
        MIME_TYPE_MAP.put("shx", "application/x-qgis");
        MIME_TYPE_MAP.put("qtl", "application/x-quicktimeplayer");
        MIME_TYPE_MAP.put("rdp", "application/x-rdp");
        MIME_TYPE_MAP.put("rpm", "application/x-redhat-package-manager");
        MIME_TYPE_MAP.put("rss", "application/x-rss+xml");
        MIME_TYPE_MAP.put("rb", "application/x-ruby");
        MIME_TYPE_MAP.put("sci", "application/x-scilab");
        MIME_TYPE_MAP.put("sce", "application/x-scilab");
        MIME_TYPE_MAP.put("xcos", "application/x-scilab-xcos");
        MIME_TYPE_MAP.put("sh", "application/x-sh");
        MIME_TYPE_MAP.put("shar", "application/x-shar");
        MIME_TYPE_MAP.put("swf", "application/x-shockwave-flash");
        MIME_TYPE_MAP.put("swfl", "application/x-shockwave-flash");
        MIME_TYPE_MAP.put("scr", "application/x-silverlight");
        MIME_TYPE_MAP.put("sql", "application/x-sql");
        MIME_TYPE_MAP.put("sit", "application/x-stuffit");
        MIME_TYPE_MAP.put("sitx", "application/x-stuffit");
        MIME_TYPE_MAP.put("sv4cpio", "application/x-sv4cpio");
        MIME_TYPE_MAP.put("sv4crc", "application/x-sv4crc");
        MIME_TYPE_MAP.put("tar", "application/x-tar");
        MIME_TYPE_MAP.put("tcl", "application/x-tcl");
        MIME_TYPE_MAP.put("gf", "application/x-tex-gf");
        MIME_TYPE_MAP.put("pk", "application/x-tex-pk");
        MIME_TYPE_MAP.put("texinfo", "application/x-texinfo");
        MIME_TYPE_MAP.put("texi", "application/x-texinfo");
        MIME_TYPE_MAP.put("~", "application/x-trash");
        MIME_TYPE_MAP.put("%", "application/x-trash");
        MIME_TYPE_MAP.put("bak", "application/x-trash");
        MIME_TYPE_MAP.put("old", "application/x-trash");
        MIME_TYPE_MAP.put("sik", "application/x-trash");
        MIME_TYPE_MAP.put("t", "application/x-troff");
        MIME_TYPE_MAP.put("tr", "application/x-troff");
        MIME_TYPE_MAP.put("roff", "application/x-troff");
        MIME_TYPE_MAP.put("man", "application/x-troff-man");
        MIME_TYPE_MAP.put("me", "application/x-troff-me");
        MIME_TYPE_MAP.put("ms", "application/x-troff-ms");
        MIME_TYPE_MAP.put("ustar", "application/x-ustar");
        MIME_TYPE_MAP.put("src", "application/x-wais-source");
        MIME_TYPE_MAP.put("wz", "application/x-wingz");
        MIME_TYPE_MAP.put("crt", "application/x-x509-ca-cert");
        MIME_TYPE_MAP.put("xcf", "application/x-xcf");
        MIME_TYPE_MAP.put("fig", "application/x-xfig");
        MIME_TYPE_MAP.put("xpi", "application/x-xpinstall");
        MIME_TYPE_MAP.put("xz", "application/x-xz");
        MIME_TYPE_MAP.put("amr", "audio/amr");
        MIME_TYPE_MAP.put("awb", "audio/amr-wb");
        MIME_TYPE_MAP.put("axa", "audio/annodex");
        MIME_TYPE_MAP.put("au", "audio/basic");
        MIME_TYPE_MAP.put("snd", "audio/basic");
        MIME_TYPE_MAP.put("csd", "audio/csound");
        MIME_TYPE_MAP.put("orc", "audio/csound");
        MIME_TYPE_MAP.put("sco", "audio/csound");
        MIME_TYPE_MAP.put("flac", "audio/flac");
        MIME_TYPE_MAP.put("mid", "audio/midi");
        MIME_TYPE_MAP.put("midi", "audio/midi");
        MIME_TYPE_MAP.put("kar", "audio/midi");
        MIME_TYPE_MAP.put("mpga", "audio/mpeg");
        MIME_TYPE_MAP.put("mpega", "audio/mpeg");
        MIME_TYPE_MAP.put("mp2", "audio/mpeg");
        MIME_TYPE_MAP.put("mp3", "audio/mpeg");
        MIME_TYPE_MAP.put("m4a", "audio/mpeg");
        MIME_TYPE_MAP.put("m3u", "audio/mpegurl");
        MIME_TYPE_MAP.put("oga", "audio/ogg");
        MIME_TYPE_MAP.put("ogg", "audio/ogg");
        MIME_TYPE_MAP.put("opus", "audio/ogg");
        MIME_TYPE_MAP.put("spx", "audio/ogg");
        MIME_TYPE_MAP.put("sid", "audio/prs.sid");
        MIME_TYPE_MAP.put("aif", "audio/x-aiff");
        MIME_TYPE_MAP.put("aiff", "audio/x-aiff");
        MIME_TYPE_MAP.put("aifc", "audio/x-aiff");
        MIME_TYPE_MAP.put("gsm", "audio/x-gsm");
        MIME_TYPE_MAP.put("m3u", "audio/x-mpegurl");
        MIME_TYPE_MAP.put("wma", "audio/x-ms-wma");
        MIME_TYPE_MAP.put("wax", "audio/x-ms-wax");
        MIME_TYPE_MAP.put("ra", "audio/x-pn-realaudio");
        MIME_TYPE_MAP.put("rm", "audio/x-pn-realaudio");
        MIME_TYPE_MAP.put("ram", "audio/x-pn-realaudio");
        MIME_TYPE_MAP.put("ra", "audio/x-realaudio");
        MIME_TYPE_MAP.put("pls", "audio/x-scpls");
        MIME_TYPE_MAP.put("sd2", "audio/x-sd2");
        MIME_TYPE_MAP.put("wav", "audio/x-wav");
        MIME_TYPE_MAP.put("alc", "chemical/x-alchemy");
        MIME_TYPE_MAP.put("cac", "chemical/x-cache");
        MIME_TYPE_MAP.put("cache", "chemical/x-cache");
        MIME_TYPE_MAP.put("csf", "chemical/x-cache-csf");
        MIME_TYPE_MAP.put("cbin", "chemical/x-cactvs-binary");
        MIME_TYPE_MAP.put("cascii", "chemical/x-cactvs-binary");
        MIME_TYPE_MAP.put("ctab", "chemical/x-cactvs-binary");
        MIME_TYPE_MAP.put("cdx", "chemical/x-cdx");
        MIME_TYPE_MAP.put("cer", "chemical/x-cerius");
        MIME_TYPE_MAP.put("c3d", "chemical/x-chem3d");
        MIME_TYPE_MAP.put("chm", "chemical/x-chemdraw");
        MIME_TYPE_MAP.put("cif", "chemical/x-cif");
        MIME_TYPE_MAP.put("cmdf", "chemical/x-cmdf");
        MIME_TYPE_MAP.put("cml", "chemical/x-cml");
        MIME_TYPE_MAP.put("cpa", "chemical/x-compass");
        MIME_TYPE_MAP.put("bsd", "chemical/x-crossfire");
        MIME_TYPE_MAP.put("csml", "chemical/x-csml");
        MIME_TYPE_MAP.put("csm", "chemical/x-csml");
        MIME_TYPE_MAP.put("ctx", "chemical/x-ctx");
        MIME_TYPE_MAP.put("cxf", "chemical/x-cxf");
        MIME_TYPE_MAP.put("cef", "chemical/x-cxf");
        MIME_TYPE_MAP.put("emb", "chemical/x-embl-dl-nucleotide");
        MIME_TYPE_MAP.put("embl", "chemical/x-embl-dl-nucleotide");
        MIME_TYPE_MAP.put("spc", "chemical/x-galactic-spc");
        MIME_TYPE_MAP.put("inp", "chemical/x-gamess-input");
        MIME_TYPE_MAP.put("gam", "chemical/x-gamess-input");
        MIME_TYPE_MAP.put("gamin", "chemical/x-gamess-input");
        MIME_TYPE_MAP.put("fch", "chemical/x-gaussian-checkpoint");
        MIME_TYPE_MAP.put("fchk", "chemical/x-gaussian-checkpoint");
        MIME_TYPE_MAP.put("cub", "chemical/x-gaussian-cube");
        MIME_TYPE_MAP.put("gau", "chemical/x-gaussian-input");
        MIME_TYPE_MAP.put("gjc", "chemical/x-gaussian-input");
        MIME_TYPE_MAP.put("gjf", "chemical/x-gaussian-input");
        MIME_TYPE_MAP.put("gal", "chemical/x-gaussian-log");
        MIME_TYPE_MAP.put("gcg", "chemical/x-gcg8-sequence");
        MIME_TYPE_MAP.put("gen", "chemical/x-genbank");
        MIME_TYPE_MAP.put("hin", "chemical/x-hin");
        MIME_TYPE_MAP.put("istr", "chemical/x-isostar");
        MIME_TYPE_MAP.put("ist", "chemical/x-isostar");
        MIME_TYPE_MAP.put("jdx", "chemical/x-jcamp-dx");
        MIME_TYPE_MAP.put("dx", "chemical/x-jcamp-dx");
        MIME_TYPE_MAP.put("kin", "chemical/x-kinemage");
        MIME_TYPE_MAP.put("mcm", "chemical/x-macmolecule");
        MIME_TYPE_MAP.put("mmd", "chemical/x-macromodel-input");
        MIME_TYPE_MAP.put("mmod", "chemical/x-macromodel-input");
        MIME_TYPE_MAP.put("mol", "chemical/x-mdl-molfile");
        MIME_TYPE_MAP.put("rd", "chemical/x-mdl-rdfile");
        MIME_TYPE_MAP.put("rxn", "chemical/x-mdl-rxnfile");
        MIME_TYPE_MAP.put("sd", "chemical/x-mdl-sdfile");
        MIME_TYPE_MAP.put("sdf", "chemical/x-mdl-sdfile");
        MIME_TYPE_MAP.put("tgf", "chemical/x-mdl-tgf");
        MIME_TYPE_MAP.put("mcif", "chemical/x-mmcif");
        MIME_TYPE_MAP.put("mol2", "chemical/x-mol2");
        MIME_TYPE_MAP.put("b", "chemical/x-molconn-Z");
        MIME_TYPE_MAP.put("gpt", "chemical/x-mopac-graph");
        MIME_TYPE_MAP.put("mop", "chemical/x-mopac-input");
        MIME_TYPE_MAP.put("mopcrt", "chemical/x-mopac-input");
        MIME_TYPE_MAP.put("mpc", "chemical/x-mopac-input");
        MIME_TYPE_MAP.put("zmt", "chemical/x-mopac-input");
        MIME_TYPE_MAP.put("moo", "chemical/x-mopac-out");
        MIME_TYPE_MAP.put("mvb", "chemical/x-mopac-vib");
        MIME_TYPE_MAP.put("asn", "chemical/x-ncbi-asn1");
        MIME_TYPE_MAP.put("prt", "chemical/x-ncbi-asn1-ascii");
        MIME_TYPE_MAP.put("ent", "chemical/x-ncbi-asn1-ascii");
        MIME_TYPE_MAP.put("val", "chemical/x-ncbi-asn1-binary");
        MIME_TYPE_MAP.put("aso", "chemical/x-ncbi-asn1-binary");
        MIME_TYPE_MAP.put("asn", "chemical/x-ncbi-asn1-spec");
        MIME_TYPE_MAP.put("pdb", "chemical/x-pdb");
        MIME_TYPE_MAP.put("ent", "chemical/x-pdb");
        MIME_TYPE_MAP.put("ros", "chemical/x-rosdal");
        MIME_TYPE_MAP.put("sw", "chemical/x-swissprot");
        MIME_TYPE_MAP.put("vms", "chemical/x-vamas-iso14976");
        MIME_TYPE_MAP.put("vmd", "chemical/x-vmd");
        MIME_TYPE_MAP.put("xtel", "chemical/x-xtel");
        MIME_TYPE_MAP.put("xyz", "chemical/x-xyz");
        MIME_TYPE_MAP.put("gif", "image/gif");
        MIME_TYPE_MAP.put("ief", "image/ief");
        MIME_TYPE_MAP.put("jp2", "image/jp2");
        MIME_TYPE_MAP.put("jpg2", "image/jp2");
        MIME_TYPE_MAP.put("jpeg", "image/jpeg");
        MIME_TYPE_MAP.put("jpg", "image/jpeg");
        MIME_TYPE_MAP.put("jpe", "image/jpeg");
        MIME_TYPE_MAP.put("jpm", "image/jpm");
        MIME_TYPE_MAP.put("jpx", "image/jpx");
        MIME_TYPE_MAP.put("jpf", "image/jpx");
        MIME_TYPE_MAP.put("pcx", "image/pcx");
        MIME_TYPE_MAP.put("png", "image/png");
        MIME_TYPE_MAP.put("svg", "image/svg+xml");
        MIME_TYPE_MAP.put("svgz", "image/svg+xml");
        MIME_TYPE_MAP.put("tiff", "image/tiff");
        MIME_TYPE_MAP.put("tif", "image/tiff");
        MIME_TYPE_MAP.put("djvu", "image/vnd.djvu");
        MIME_TYPE_MAP.put("djv", "image/vnd.djvu");
        MIME_TYPE_MAP.put("ico", "image/vnd.microsoft.icon");
        MIME_TYPE_MAP.put("wbmp", "image/vnd.wap.wbmp");
        MIME_TYPE_MAP.put("cr2", "image/x-canon-cr2");
        MIME_TYPE_MAP.put("crw", "image/x-canon-crw");
        MIME_TYPE_MAP.put("ras", "image/x-cmu-raster");
        MIME_TYPE_MAP.put("cdr", "image/x-coreldraw");
        MIME_TYPE_MAP.put("pat", "image/x-coreldrawpattern");
        MIME_TYPE_MAP.put("cdt", "image/x-coreldrawtemplate");
        MIME_TYPE_MAP.put("cpt", "image/x-corelphotopaint");
        MIME_TYPE_MAP.put("erf", "image/x-epson-erf");
        MIME_TYPE_MAP.put("art", "image/x-jg");
        MIME_TYPE_MAP.put("jng", "image/x-jng");
        MIME_TYPE_MAP.put("bmp", "image/x-ms-bmp");
        MIME_TYPE_MAP.put("nef", "image/x-nikon-nef");
        MIME_TYPE_MAP.put("orf", "image/x-olympus-orf");
        MIME_TYPE_MAP.put("psd", "image/x-photoshop");
        MIME_TYPE_MAP.put("pnm", "image/x-portable-anymap");
        MIME_TYPE_MAP.put("pbm", "image/x-portable-bitmap");
        MIME_TYPE_MAP.put("pgm", "image/x-portable-graymap");
        MIME_TYPE_MAP.put("ppm", "image/x-portable-pixmap");
        MIME_TYPE_MAP.put("rgb", "image/x-rgb");
        MIME_TYPE_MAP.put("xbm", "image/x-xbitmap");
        MIME_TYPE_MAP.put("xpm", "image/x-xpixmap");
        MIME_TYPE_MAP.put("xwd", "image/x-xwindowdump");
        MIME_TYPE_MAP.put("eml", "message/rfc822");
        MIME_TYPE_MAP.put("igs", "model/iges");
        MIME_TYPE_MAP.put("iges", "model/iges");
        MIME_TYPE_MAP.put("msh", "model/mesh");
        MIME_TYPE_MAP.put("mesh", "model/mesh");
        MIME_TYPE_MAP.put("silo", "model/mesh");
        MIME_TYPE_MAP.put("wrl", "model/vrml");
        MIME_TYPE_MAP.put("vrml", "model/vrml");
        MIME_TYPE_MAP.put("x3dv", "model/x3d+vrml");
        MIME_TYPE_MAP.put("x3d", "model/x3d+xml");
        MIME_TYPE_MAP.put("x3db", "model/x3d+binary");
        MIME_TYPE_MAP.put("appcache", "text/cache-manifest");
        MIME_TYPE_MAP.put("ics", "text/calendar");
        MIME_TYPE_MAP.put("icz", "text/calendar");
        MIME_TYPE_MAP.put("css", "text/css");
        MIME_TYPE_MAP.put("csv", "text/csv");
        MIME_TYPE_MAP.put("323", "text/h323");
        MIME_TYPE_MAP.put("html", "text/html");
        MIME_TYPE_MAP.put("htm", "text/html");
        MIME_TYPE_MAP.put("shtml", "text/html");
        MIME_TYPE_MAP.put("uls", "text/iuls");
        MIME_TYPE_MAP.put("mml", "text/mathml");
        MIME_TYPE_MAP.put("asc", "text/plain");
        MIME_TYPE_MAP.put("txt", "text/plain");
        MIME_TYPE_MAP.put("text", "text/plain");
        MIME_TYPE_MAP.put("pot", "text/plain");
        MIME_TYPE_MAP.put("brf", "text/plain");
        MIME_TYPE_MAP.put("srt", "text/plain");
        MIME_TYPE_MAP.put("rtx", "text/richtext");
        MIME_TYPE_MAP.put("sct", "text/scriptlet");
        MIME_TYPE_MAP.put("wsc", "text/scriptlet");
        MIME_TYPE_MAP.put("tm", "text/texmacs");
        MIME_TYPE_MAP.put("tsv", "text/tab-separated-values");
        MIME_TYPE_MAP.put("ttl", "text/turtle");
        MIME_TYPE_MAP.put("vcf", "text/vcard");
        MIME_TYPE_MAP.put("vcard", "text/vcard");
        MIME_TYPE_MAP.put("jad", "text/vnd.sun.j2me.app-descriptor");
        MIME_TYPE_MAP.put("wml", "text/vnd.wap.wml");
        MIME_TYPE_MAP.put("wmls", "text/vnd.wap.wmlscript");
        MIME_TYPE_MAP.put("bib", "text/x-bibtex");
        MIME_TYPE_MAP.put("boo", "text/x-boo");
        MIME_TYPE_MAP.put("h++", "text/x-c++hdr");
        MIME_TYPE_MAP.put("hpp", "text/x-c++hdr");
        MIME_TYPE_MAP.put("hxx", "text/x-c++hdr");
        MIME_TYPE_MAP.put("hh", "text/x-c++hdr");
        MIME_TYPE_MAP.put("c++", "text/x-c++src");
        MIME_TYPE_MAP.put("cpp", "text/x-c++src");
        MIME_TYPE_MAP.put("cxx", "text/x-c++src");
        MIME_TYPE_MAP.put("cc", "text/x-c++src");
        MIME_TYPE_MAP.put("h", "text/x-chdr");
        MIME_TYPE_MAP.put("htc", "text/x-component");
        MIME_TYPE_MAP.put("csh", "text/x-csh");
        MIME_TYPE_MAP.put("c", "text/x-csrc");
        MIME_TYPE_MAP.put("d", "text/x-dsrc");
        MIME_TYPE_MAP.put("diff", "text/x-diff");
        MIME_TYPE_MAP.put("patch", "text/x-diff");
        MIME_TYPE_MAP.put("hs", "text/x-haskell");
        MIME_TYPE_MAP.put("java", "text/x-java");
        MIME_TYPE_MAP.put("ly", "text/x-lilypond");
        MIME_TYPE_MAP.put("lhs", "text/x-literate-haskell");
        MIME_TYPE_MAP.put("moc", "text/x-moc");
        MIME_TYPE_MAP.put("p", "text/x-pascal");
        MIME_TYPE_MAP.put("pas", "text/x-pascal");
        MIME_TYPE_MAP.put("gcd", "text/x-pcs-gcd");
        MIME_TYPE_MAP.put("pl", "text/x-perl");
        MIME_TYPE_MAP.put("pm", "text/x-perl");
        MIME_TYPE_MAP.put("py", "text/x-python");
        MIME_TYPE_MAP.put("scala", "text/x-scala");
        MIME_TYPE_MAP.put("etx", "text/x-setext");
        MIME_TYPE_MAP.put("sfv", "text/x-sfv");
        MIME_TYPE_MAP.put("sh", "text/x-sh");
        MIME_TYPE_MAP.put("tcl", "text/x-tcl");
        MIME_TYPE_MAP.put("tk", "text/x-tcl");
        MIME_TYPE_MAP.put("tex", "text/x-tex");
        MIME_TYPE_MAP.put("ltx", "text/x-tex");
        MIME_TYPE_MAP.put("sty", "text/x-tex");
        MIME_TYPE_MAP.put("cls", "text/x-tex");
        MIME_TYPE_MAP.put("vcs", "text/x-vcalendar");
        MIME_TYPE_MAP.put("3gp", "video/3gpp");
        MIME_TYPE_MAP.put("axv", "video/annodex");
        MIME_TYPE_MAP.put("dl", "video/dl");
        MIME_TYPE_MAP.put("dif", "video/dv");
        MIME_TYPE_MAP.put("dv", "video/dv");
        MIME_TYPE_MAP.put("fli", "video/fli");
        MIME_TYPE_MAP.put("gl", "video/gl");
        MIME_TYPE_MAP.put("mpeg", "video/mpeg");
        MIME_TYPE_MAP.put("mpg", "video/mpeg");
        MIME_TYPE_MAP.put("mpe", "video/mpeg");
        MIME_TYPE_MAP.put("ts", "video/MP2T");
        MIME_TYPE_MAP.put("mp4", "video/mp4");
        MIME_TYPE_MAP.put("qt", "video/quicktime");
        MIME_TYPE_MAP.put("mov", "video/quicktime");
        MIME_TYPE_MAP.put("ogv", "video/ogg");
        MIME_TYPE_MAP.put("webm", "video/webm");
        MIME_TYPE_MAP.put("mxu", "video/vnd.mpegurl");
        MIME_TYPE_MAP.put("flv", "video/x-flv");
        MIME_TYPE_MAP.put("lsf", "video/x-la-asf");
        MIME_TYPE_MAP.put("lsx", "video/x-la-asf");
        MIME_TYPE_MAP.put("mng", "video/x-mng");
        MIME_TYPE_MAP.put("asf", "video/x-ms-asf");
        MIME_TYPE_MAP.put("asx", "video/x-ms-asf");
        MIME_TYPE_MAP.put("wm", "video/x-ms-wm");
        MIME_TYPE_MAP.put("wmv", "video/x-ms-wmv");
        MIME_TYPE_MAP.put("wmx", "video/x-ms-wmx");
        MIME_TYPE_MAP.put("wvx", "video/x-ms-wvx");
        MIME_TYPE_MAP.put("avi", "video/x-msvideo");
        MIME_TYPE_MAP.put("movie", "video/x-sgi-movie");
        MIME_TYPE_MAP.put("mpv", "video/x-matroska");
        MIME_TYPE_MAP.put("mkv", "video/x-matroska");
        MIME_TYPE_MAP.put("ice", "x-conference/x-cooltalk");
        MIME_TYPE_MAP.put("sisx", "x-epoc/x-sisx-app");
        MIME_TYPE_MAP.put("vrm", "x-world/x-vrml");
        MIME_TYPE_MAP.put("vrml", "x-world/x-vrml");
        MIME_TYPE_MAP.put("wrl", "x-world/x-vrml");

        // * Types missing from the generated list above
        MIME_TYPE_MAP.put("avif", "image/avif");
        MIME_TYPE_MAP.put("heic", "image/heic");
        MIME_TYPE_MAP.put("heif", "image/heif");
        MIME_TYPE_MAP.put("webp", "image/webp");
        MIME_TYPE_MAP.put("woff2", "font/woff2");
        MIME_TYPE_MAP.put("mjs", "text/javascript");
        MIME_TYPE_MAP.put("wasm", "application/wasm");
        MIME_TYPE_MAP.put("md", "text/markdown");
    }
}
