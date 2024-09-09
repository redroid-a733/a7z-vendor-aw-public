package com.softwinner.awsysteminfo;

import android.content.Context;
import android.util.Log;

import com.google.android.material.tabs.TabLayout;
import com.softwinner.awsysteminfo.data.BaseInfo;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

public class ConfigManager {
    private final static String TAG = "ConfigManager";

    private static final boolean DEBUG = Log.isLoggable(TAG, Log.DEBUG);
    private static final boolean ISDEBUG = true;
    private boolean mInitialized = false;

    private void debug(String msg) {
        if (DEBUG || ISDEBUG)
            Log.d(TAG, msg);
    }

    private final static String XML_KEY = "key";
    private final static String XML_KEY_TYPE = "type";
    private final static String XML_KEY_TITLE = "title";
    private final static String XML_KEY_CLASS = "class";

    private final static String TYPE_TAB = "tab";
    private final static String TYPE_ITEM = "item";

    private ArrayList<String> mKeyList = null;
    private Map<String, String> mTabMap = null;
    private Map<String, BaseInfo> mInstanceMap = null;

    private volatile static ConfigManager instance = null;

    private Context mContext;

    public static ConfigManager getInstance() {
        if (instance == null) {
            synchronized (ConfigManager.class) {
                if (instance == null) {
                    instance = new ConfigManager();
                }
            }
        }
        return instance;
    }

    public ConfigManager() {

    }

    private void parseXmlElement(Element ele) {
        if (ele == null) return;
        String eleKey = ele.getAttribute(XML_KEY);
        String eleType = ele.getAttribute(XML_KEY_TYPE);
        String className = ele.getAttribute(XML_KEY_CLASS);

        switch (eleType) {
            case TYPE_TAB:
                if (eleType != null && className != null) {
                    mKeyList.add(eleKey);
                    mTabMap.put(eleKey, className);
                    Class cls = null;
                    try {
                        cls = Class.forName(className);
                        BaseInfo info = (BaseInfo) cls.getDeclaredConstructor(Context.class).newInstance(mContext);
                        mInstanceMap.put(eleKey, info);
                    } catch (ClassNotFoundException e) {
                        e.printStackTrace();
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    } catch (InstantiationException e) {
                        e.printStackTrace();
                    } catch (NoSuchMethodException e) {
                        e.printStackTrace();
                    } catch (InvocationTargetException e) {
                        e.printStackTrace();
                    }

                }
            default:
                return;
        }
    }

    private void parseXml() {
        Element root = null;
        try {
            InputStream reader = mContext.getResources().getAssets().open("device_info_config.xml");
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(reader);
            reader.close();
            document.getDocumentElement().normalize();
            root = document.getDocumentElement();
        } catch (IOException | ParserConfigurationException | SAXException e) {
            e.printStackTrace();
        }

        if (root != null) {
            NodeList nodeList = root.getChildNodes();
            for (int i=0; i<nodeList.getLength(); i++) {
                Node node = nodeList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE &&  node.getNodeName().equals("Info")) {
                    Element ele = (Element) node;
                    parseXmlElement(ele);
                }
            }
            mInitialized = true;
        }
    }

    public boolean init(Context context) {
        mContext = context;
        mKeyList = new ArrayList<>();
        mTabMap = new HashMap<>();
        mInstanceMap = new HashMap<>();
        parseXml();
        return mInitialized;
    }

    public Map<String, String> getTabMap() {
        return mTabMap;
    }

    public Map<String, BaseInfo> getInstanceMap() {
        return mInstanceMap;
    }

    public List<String> getKeyList() {
        return mKeyList;
    }

}
