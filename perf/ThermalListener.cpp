/*
 * Copyright (C) 2026 acerhizmq
 *
 * SPDX-License-Identifier: Apache-2.0
 */

#include <android-base/file.h>
#include <android-base/parseint.h>
#include <android-base/properties.h>
#include <android-base/strings.h>

#include <atomic>
#include <string>
#include <vector>

// The board temperature mi_thermald publishes, in millidegrees. The limits are the ones its own
// profiles use to stop boosting.
static constexpr char kBoardTemp[] = "/sys/class/thermal/thermal_message/board_sensor_temp";
static constexpr int kStopBoost = 48000;
static constexpr int kResumeBoost = 45000;

// XiaomiParts' game engine switch
static constexpr char kEnabledProp[] = "persist.sys.parts.qgpe";

// libapengine links against these exact symbols and skips its boosts while mitigation is on.
class ThermalListener {
  public:
    static ThermalListener* getInstance();
    int enableThermalRules(std::vector<std::string> rules);
    int disableThermalRules(std::vector<std::string> rules);
    bool getThermalMitigation();
    void setThermalMitigation(bool mitigation);

  private:
    std::atomic_bool mRequested = false;
    std::atomic_bool mHot = false;
};

ThermalListener* ThermalListener::getInstance() {
    static ThermalListener instance;
    return &instance;
}

int ThermalListener::enableThermalRules(std::vector<std::string>) {
    return 0;
}

int ThermalListener::disableThermalRules(std::vector<std::string>) {
    return 0;
}

bool ThermalListener::getThermalMitigation() {
    if (mRequested || !android::base::GetBoolProperty(kEnabledProp, false)) return true;

    std::string value;
    int temp;
    // No boost without a temperature
    if (!android::base::ReadFileToString(kBoardTemp, &value) ||
        !android::base::ParseInt(android::base::Trim(value), &temp)) {
        return true;
    }
    mHot = temp >= (mHot ? kResumeBoost : kStopBoost);
    return mHot;
}

void ThermalListener::setThermalMitigation(bool mitigation) {
    mRequested = mitigation;
}
