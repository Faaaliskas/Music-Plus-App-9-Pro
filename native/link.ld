ENTRY(loader_entry)
SECTIONS {
    . = 0x00000000;
    .text : {
        *(.text.entry)
        *(.text*)
        *(.rodata*)
    }
}
