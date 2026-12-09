# Vertical tick execution

This implementation partitions calculations by subsystem, not by world region. It does not move arbitrary Minecraft world methods to executors.

| Subsystem | Calculation | Live-world writes and plugin callbacks |
| --- | --- | --- |
| Pathfinding | Existing bounded Florium pathfinder workers, using snapshots | Existing navigation result application on the tick thread |
| Entity collision candidate search | Dedicated COLLISIONS lane after coordinator startup | Existing tick-thread collision application |
| Wheat, carrots, potatoes | Optional PLANTS lane, immutable captured inputs | Same-tick barrier before block events and entity AI |
| Other random ticks, redstone, scheduled blocks/fluids, block entities, entity goals | Tick thread | Tick thread |
| Chunk loading and networking | Existing Moonrise / network executors | Existing thread ownership rules |

The full entity AI tick, fluids, redstone and inventories have not been converted to independent workers. These methods share mutable world state. Registering a lane does not make a subsystem thread-safe.

## Queue and barriers

`VerticalTickCoordinator.submit` schedules snapshot-only calculations on a bounded subsystem executor. A managed worker can call `invokeOnMain` to request live-world work. The owner must use `await`, which pumps these requests while waiting, rather than `Future.get` or `join` on an incomplete phase.

Nested submissions from a synchronous main-thread callback execute inline. Waiting inside that callback for its still-running outer phase throws immediately instead of deadlocking. Exceptions complete the corresponding future exceptionally. Shutdown rejects new work, releases pending main-thread calls and cancels queued worker jobs.

Synchronous Bukkit events originating in managed workers are dispatched through this queue. Ordinary asynchronous Bukkit events retain their asynchronous behavior. This does not redefine Bukkit scheduler timing: blocking a worker on `BukkitScheduler.callSyncMethod().get()` is not a supported replacement for `invokeOnMain`.

Workers must not hold world locks while invoking the owner, access live chunks/entities, or block on another job in their own bounded executor. All engine jobs introduced here obey the snapshot-only rule. Arbitrary plugin waits and locks cannot be made deadlock-free by a queue.

## Experimental plant phase

Enable with `-Dflorium.vertical-plants=true` before the server starts. The default is off because batching changes the order of crop growth relative to other random ticks. This is API thread compatibility, not a claim of identical Paper random-tick ordering.

Only wheat, carrots and potatoes are handled. Custom growth implementations, other plants and unloaded-neighbor cases retain synchronous execution. Reusable batches capture block states, soil moisture, neighboring crop layout, configured modifiers and the main-thread random draw. Workers compute growth decisions using primitive data only. The owner validates snapshots before firing `BlockGrowEvent`, recalculates changed surroundings and discards results whose target block has changed. No growth result is intentionally deferred to the next tick.

Snapshot capture, validation and queueing have costs. There is no throughput improvement claim without comparing representative server workloads; small batches can cost more than synchronous crop arithmetic. Further systems require their own snapshot format, commit validation and ordering tests before being moved off-thread.
