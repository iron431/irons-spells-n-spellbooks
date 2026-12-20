package io.redspace.ironsspellbooks.entity.mobs;

import io.redspace.ironsspellbooks.data.MagicData;

public interface AntiMagicSusceptible {

    void onAntiMagic(MagicData playerMagicData);

}
