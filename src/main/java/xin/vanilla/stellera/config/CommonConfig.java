package xin.vanilla.stellera.config;

import net.minecraftforge.common.ForgeConfigSpec;
import xin.vanilla.stellera.StelleraRaid;

public class CommonConfig {

    public static final ForgeConfigSpec COMMON_CONFIG;


    // region 基础设置


    // endregion 基础设置


    // region 自定义指令

    /**
     * 命令前缀
     */
    public static final ForgeConfigSpec.ConfigValue<String> COMMAND_PREFIX;

    /**
     * 设置语言
     */
    public static final ForgeConfigSpec.ConfigValue<String> COMMAND_LANGUAGE;

    /**
     * 设置虚拟权限
     */
    public static final ForgeConfigSpec.ConfigValue<String> COMMAND_VIRTUAL_OP;

    // endregion 自定义指令


    // region 简化指令

    /**
     * 设置语言
     */
    public static final ForgeConfigSpec.BooleanValue CONCISE_LANGUAGE;

    /**
     * 设置虚拟权限
     */
    public static final ForgeConfigSpec.BooleanValue CONCISE_VIRTUAL_OP;

    // endregion 简化指令


    static {
        ForgeConfigSpec.Builder SERVER_BUILDER = new ForgeConfigSpec.Builder();

        // 定义基础设置
        {
            SERVER_BUILDER.comment("Base Settings", "基础设置").push("common");


            SERVER_BUILDER.pop();
        }


        // 定义自定义指令配置
        {
            SERVER_BUILDER.comment("Custom Command Settings, don't add prefix '/'", "自定义指令，请勿添加前缀'/'").push("command");

            // 命令前缀
            COMMAND_PREFIX = SERVER_BUILDER
                    .comment("The prefix of the command, please only use English characters and underscores, otherwise it may cause problems.",
                            "指令前缀，请仅使用英文字母及下划线，否则可能会出现问题。")
                    .define("commandPrefix", StelleraRaid.DEFAULT_COMMAND_PREFIX);

            // 设置语言
            COMMAND_LANGUAGE = SERVER_BUILDER
                    .comment("This command is used to set the language."
                            , "设置语言的指令。")
                    .define("commandLanguage", "language");


            // 设置虚拟权限
            COMMAND_VIRTUAL_OP = SERVER_BUILDER
                    .comment("The command to set virtual permission."
                            , "设置虚拟权限的指令。")
                    .define("commandVirtualOp", "opv");

            SERVER_BUILDER.pop();
        }


        // 定义简化指令
        {
            SERVER_BUILDER.comment("Concise Command Settings", "简化指令").push("concise");

            CONCISE_LANGUAGE = SERVER_BUILDER
                    .comment("Enable or disable the concise version of the 'Set the language' command.",
                            "是否启用无前缀版本的 '设置语言' 指令。")
                    .define("conciseLanguage", false);

            CONCISE_VIRTUAL_OP = SERVER_BUILDER
                    .comment("Enable or disable the concise version of the 'Set virtual permission' command.",
                            "是否启用无前缀版本的 '设置虚拟权限' 指令。")
                    .define("conciseVirtualOp", false);

            SERVER_BUILDER.pop();

        }

        COMMON_CONFIG = SERVER_BUILDER.build();
    }


    /**
     * 重置服务器配置文件
     */
    public static void resetConfig() {

        COMMAND_PREFIX.set(StelleraRaid.DEFAULT_COMMAND_PREFIX);
        COMMAND_LANGUAGE.set("language");
        COMMAND_VIRTUAL_OP.set("opv");

        CONCISE_LANGUAGE.set(false);
        CONCISE_VIRTUAL_OP.set(false);

        COMMON_CONFIG.save();
    }

    public static void bake() {

    }

}
