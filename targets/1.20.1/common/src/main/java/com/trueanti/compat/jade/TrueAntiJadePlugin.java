package com.trueanti.compat.jade;

import com.trueanti.block.AntiblockBlock;
import com.trueanti.block.AntiblockBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class TrueAntiJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(AntiblockJadeProvider.INSTANCE, AntiblockBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(AntiblockJadeProvider.INSTANCE, AntiblockBlock.class);
    }
}
