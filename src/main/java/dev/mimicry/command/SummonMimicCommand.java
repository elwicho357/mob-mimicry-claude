package dev.mimicry.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.mimicry.mimic.MimicManager;
import dev.mimicry.mimic.MimicType;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.Arrays;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class SummonMimicCommand {
    private SummonMimicCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        // Argumento "word" (vanilla) para que clientes sin el mod puedan conectarse.
        dispatcher.register(literal("summonmimic")
                .requires(source -> source.hasPermissionLevel(2))
                .then(argument("tipo", StringArgumentType.word())
                        .suggests((context, builder) -> CommandSource.suggestMatching(
                                Arrays.stream(MimicType.values()).map(MimicType::asString), builder))
                        .executes(SummonMimicCommand::run)));
    }

    private static int run(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        MimicType type = MimicType.byId(StringArgumentType.getString(context, "tipo"));
        if (type == null) {
            source.sendError(Text.literal("Tipo desconocido. Usa Tab para ver la lista."));
            return 0;
        }

        ServerWorld world = source.getWorld();
        PathAwareEntity mob = type.baseType().create(world);
        if (mob == null) return 0;

        // 5 bloques por delante (fuera del rango de la vaca); si no cabe, en tu sitio.
        Vec3d origin = source.getPosition();
        Vec3d front = origin.add(Vec3d.fromPolar(0, source.getRotation().y).multiply(5));
        mob.refreshPositionAndAngles(front.x, front.y, front.z, source.getRotation().y + 180, 0);
        if (!world.isSpaceEmpty(mob)) {
            mob.refreshPositionAndAngles(origin.x, origin.y, origin.z, 0, 0);
        }

        mob.initialize(world, world.getLocalDifficulty(mob.getBlockPos()), SpawnReason.COMMAND, null);
        MimicManager.assign(mob, type); // sustituye lo que saliera en el sorteo
        world.spawnEntity(mob);

        source.sendFeedback(() -> Text.literal("Mímico invocado: " + type.asString()), true);
        return 1;
    }
}
