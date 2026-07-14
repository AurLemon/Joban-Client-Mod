execute as @a run gamemode creative
execute as @a run time set noon
execute as @a run weather clear
execute as @a run effect clear
execute as @a run scoreboard players set @s jsblock_visual_smoke 1
execute as @a run forceload add 0 -8 24 8
execute as @a run fill 0 99 -2 24 103 8 minecraft:air
execute as @a run fill -2 99 -4 26 99 10 minecraft:stone
execute as @a run setblock 3 100 0 jsblock:spot_lamp
execute as @a run setblock 5 100 0 jsblock:light_block
execute as @a run setblock 7 100 0 jsblock:mtr_stairs
execute as @a run setblock 9 100 0 jsblock:departure_timer
execute as @a run setblock 10 100 1 minecraft:stone
execute as @a run setblock 11 100 0 jsblock:subsidy_machine
execute as @a run setblock 13 100 0 jsblock:water_machine
execute as @a run setblock 13 101 0 jsblock:water_machine
execute as @a run setblock 15 100 0 jsblock:pids_1a
execute as @a run setblock 16 100 0 jsblock:pids_1a
execute as @a run data merge block 15 100 0 {message0:"TEST DESTINATION",message1:"NORTHBOUND",message2:"ARRIVES 2 MIN",preset_id:"pids_1a"}
execute as @a run data get block 15 100 0
execute as @a run setblock 18 100 0 msd:yuuni_pids
execute as @a run setblock 19 100 0 msd:catenary_with_long
execute as @a run setblock 20 100 0 russianmetro:moscow_old_ticket_barrier_entrance
execute as @a run setblock 21 100 0 londonunderground:morden_sign
tp @a 11.5 103 8.5 180 8
execute as @a run data get entity @s Pos
say VISUAL_SMOKE_BLOCKS_READY
say VISUAL_SMOKE_PLACED
