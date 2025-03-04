package com.softwinner.awvideoin.camera;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

//<CameraCfgLists>
//     <CameraCfg cameraId="0" device_type="HDMIIN" degree="90" facing="1" jpegOrientation="0"/>
//     <CameraCfg cameraId="1" device_type="DPIN"   degree="180" facing="1" jpegOrientation="0"/>
//     <CameraCfg cameraId="2" device_type="CSI"    degree="0" facing="1" jpegOrientation="0"/>
//</CameraCfgLists>
@Deprecated
public class VideoInInfoFileParser {
    private static final String ns = null;

    private static int parseIntOrDefault(String s, int defaultValue) {
        if (s == null || s.isEmpty()) {
            return defaultValue;
        }
        return Integer.parseInt(s);
    }

    public List<VideoInInfo> parser(InputStream inputStream) throws Exception {

        DocumentBuilder docBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();

        Document doc = docBuilder.parse(inputStream);
        NodeList cfgLists = doc.getElementsByTagName("CameraCfg");
        List<VideoInInfo> list = new ArrayList<>();
        for (int i = 0; i < cfgLists.getLength(); i++) {
            Element cameraElement = (Element) cfgLists.item(i);
            VideoInInfo cameraCfg = new VideoInInfo(
                    cameraElement.getAttribute("cameraId"),
                    cameraElement.getAttribute("device_type"),
                    0, 0, "",
                    parseIntOrDefault(cameraElement.getAttribute("degree"), 0),
                    parseIntOrDefault(cameraElement.getAttribute("facing"), 0),
                    parseIntOrDefault(cameraElement.getAttribute("jpegOrientation"), 0),-1);
            list.add(cameraCfg);
        }

        return list;
    }

    public static List<VideoInInfo> parseFile(File file) {
        if (!file.exists() || !file.canRead()) {
            return Collections.emptyList();
        }
        try (FileInputStream fileInputStream = new FileInputStream(file);) {
            return new VideoInInfoFileParser().parser(fileInputStream);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Collections.emptyList();
    }


}
