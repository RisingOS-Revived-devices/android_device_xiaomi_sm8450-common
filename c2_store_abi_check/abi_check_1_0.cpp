//
// SPDX-FileCopyrightText: The LineageOS Project
// SPDX-License-Identifier: Apache-2.0
//

#include <codec2/hidl/1.0/ComponentStore.h>

// RefBase is inherited virtually and so sits at the end of the object, where
// any growth moves mRefs past the allocation the QTI c2 blobs make with a
// size baked in. extract-files.py patches that MOVZ to 0x160; repatch it if
// the store outgrows it.
static_assert(
        sizeof(android::hardware::media::c2::V1_0::utils::ComponentStore) <= 0x160,
        "sizeof(ComponentStore) outgrew the QTI c2 service allocation; repatch the blobs");
