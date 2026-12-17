/*
 * Copyright (C) 2024 The LineageOS Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

#pragma once

#include <chrono>
#include <memory>

#include <display/drm/mi_disp.h>

bool readBool(int fd);
std::shared_ptr<disp_event_resp> parseDispEvent(int fd);

// Sleep until at least minInterval has passed since the previous call, so a
// sysfs node that keeps reporting events cannot spin a notifier loop.
void throttleWakeup(std::chrono::steady_clock::time_point* last,
                    std::chrono::milliseconds minInterval);
