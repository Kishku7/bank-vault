package com.kishku7.bankvault.client;

import com.kishku7.bankvault.BankVault;
import com.kishku7.bankvault.net.ModNetworking;
import com.kishku7.bankvault.registry.ModMenus;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
/* [[[cog
import compat_core
if compat_core.ui264(ver):
    cog.outl("import net.minecraft.client.core.registries.ClientRegistries;")
    cog.outl("import net.minecraft.client.gui.screens.MenuScreens;")
    cog.outl("import net.neoforged.neoforge.registries.DeferredRegister;")
else:
    cog.outl("import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;")
]]] */
/* [[[end]]] */

/** NeoForge client bootstrap: menu screen registration + the S2C payload sinks (fabric's
 *  ClientPlayNetworking receivers). Only ever loaded on the client dist. */
public final class BankVaultNeoForgeClient {

    private BankVaultNeoForgeClient() {}

    public static void init(IEventBus modBus) {
        BankVault.LOGGER.info("[Bank Vault] client initializing");
        registerScreens(modBus);

        // The screen is created by the menu open; this payload carries the virtual vault grid.
        ModNetworking.vaultSyncSink = payload -> {
            Minecraft mc = Minecraft.getInstance();
            if (com.kishku7.bankvault.BvCompat.currentScreen(mc) instanceof BankVaultScreen screen) screen.updateData(payload);
        };
        // v1.2 last-use memory: arrives right before the menu-open packet; cached for screen init.
        ModNetworking.uiStateSink = payload -> ClientUiState.set(payload.lastTab(), payload.sorts(),
                payload.showSections(), payload.pins());
        ModNetworking.sharingSink = payload -> {
            Minecraft mc = Minecraft.getInstance();
            if (com.kishku7.bankvault.BvCompat.currentScreen(mc) instanceof BankVaultScreen screen) screen.updateSharing(payload);
        };
    }

    /* [[[cog
    import compat_core
    if compat_core.ui264(ver):
        # 26.4: RegisterMenuScreensEvent is gone; screens are entries in a client registry keyed by menu id
        body = ["private static void registerScreens(IEventBus modBus) {",
                "    DeferredRegister<MenuScreens.ScreenConstructor<?, ?>> screens =",
                "            DeferredRegister.create(ClientRegistries.MENU_SCREEN, BankVault.MOD_ID);",
                "    MenuScreens.ScreenConstructor<com.kishku7.bankvault.inventory.BankVaultMenu, BankVaultScreen> ctor =",
                "            BankVaultScreen::new;",
                "    screens.register(\"bank_vault\", () -> ctor);",
                "    screens.register(modBus);",
                "}"]
    else:
        body = ["private static void registerScreens(IEventBus modBus) {",
                "    modBus.addListener(RegisterMenuScreensEvent.class,",
                "            event -> event.register(ModMenus.BANK_VAULT, BankVaultScreen::new));",
                "}"]
    for ln in body:
        cog.outl("    " + ln)
    ]]] */
    /* [[[end]]] */
}
