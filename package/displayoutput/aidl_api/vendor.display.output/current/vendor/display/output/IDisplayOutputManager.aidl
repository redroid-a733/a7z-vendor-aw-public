/*
 * Copyright (C) 2020 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
///////////////////////////////////////////////////////////////////////////////
// THIS FILE IS IMMUTABLE. DO NOT EDIT IN ANY CASE.                          //
///////////////////////////////////////////////////////////////////////////////

// This file is a snapshot of an AIDL file. Do not edit it manually. There are
// two cases:
// 1). this is a frozen version file - do not edit this in any case.
// 2). this is a 'current' file. If you make a backwards compatible change to
//     the interface (from the latest frozen version), the build system will
//     prompt you to update this file with `m <name>-update-api`.
//
// You must not make a backward incompatible change to any AIDL file built
// with the aidl_interface module type with versions property set. The module
// type is used to build AIDL files in a way that they can be used across
// independently updatable components of the system. If a device is shipped
// with such a backward incompatible change, it has a high risk of breaking
// later when a module using the interface is updated, e.g., Mainline modules.

package vendor.display.output;
@VintfStability
interface IDisplayOutputManager {
  void debug(boolean on);
  int getDisplayOutput(int display);
  int setDisplayOutput(int display, int format);
  int getDisplayOutputType(int display);
  int getDisplayOutputMode(int display);
  int setDisplayOutputMode(int display, int mode);
  int getDisplayOutputPixelFormat(int display);
  int setDisplayOutputPixelFormat(int display, int format);
  int getDisplayOutputCurDataspaceMode(int display);
  int getDisplayOutputDataspaceMode(int display);
  int setDisplayOutputDataspaceMode(int display, int mode);
  boolean isSupportHdmiMode(int display, int mode);
  int[] getSupportModes(int display, int type);
  boolean getHdmiFullscreen(int display);
  int setHdmiFullscreen(int display, boolean full);
  int getDisplaySupport3DMode(int display);
  int getDisplay3DMode(int display);
  int setDisplay3DMode(int display, int mode, int videoCropHeight);
  int setDisplay3DLayerOffset(int display, int offset);
  int[] getDisplayMargin(int display);
  int[] getDisplayOffset(int display);
  int setDisplayMargin(int display, int margin_x, int margin_y);
  int setDisplayOffset(int display, int offset_x, int offset_y);
  int getEnhanceComponent(int display, int type);
  int setEnhanceComponent(int display, int type, int value);
  int getSmartBacklight(int display);
  int setSmartBacklight(int display, int mode);
  boolean getReadingMode(int display);
  int setReadingMode(int display, boolean on);
  int getColorTemperature(int display);
  int setColorTemperature(int display, int value);
  boolean supportedSNRSetting(int display);
  int getSNRFeatureMode(int display);
  int[] getSNRStrength(int display);
  int setSNRConfig(int display, int mode, int ystrength, int ustrength, int vstrength);
  int getHdmiNativeMode(int display);
  int getHdmiUserSetting(int display);
  int configHdcp(boolean enable);
  int getConnectedHdcpLevel();
  int getAuthorizedStatus();
  boolean getBlackWhiteMode(int display);
  int setBlackWhiteMode(int display, boolean on);
  int setRepluginExternalDisplay(int type, int value);
  int getRepluginExternalDisplay(int type);
  int setMaxLuminance(int display, int maxLuminance);
  int getMaxLuminance(int display);
  void setDisplayConfig(in String key, in String value);
  String getDisplayConfig(in String key, in String default_value);
  int[] getConnectorPriority();
  int setConnectorPriority(int connectorType, int connectorId, int priority, boolean isLast);
  String getDynamicLogoName(int display);
  int setDynamicLogoName(int display, char logo_item, boolean isLast);
}
