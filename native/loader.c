#include <stdint.h>

typedef int (*open_fn)(const char *path, int oflag, ...);
typedef int (*read_fn)(int fd, void *buf, uint32_t count);
typedef int (*close_fn)(int fd);
typedef void *(*malloc_fn)(uint32_t size);

__attribute__((section(".text.entry")))
int loader_entry(void) {
    volatile uint32_t *dbg = (volatile uint32_t *)0x2015E200;
    dbg[0] = 0x11111111;
    dbg[1] = 0xAAAAAAAA;
    dbg[2] = 0xAAAAAAAA;
    dbg[3] = 0xAAAAAAAA;
    dbg[4] = 0xAAAAAAAA;

    char path[16];
    path[0] = '/'; path[1] = 't'; path[2] = 'm'; path[3] = 'p';
    path[4] = '/'; path[5] = 'a'; path[6] = 'p'; path[7] = 'p';
    path[8] = '.'; path[9] = 'b'; path[10] = 'i'; path[11] = 'n';
    path[12] = 0;

    open_fn  fn_open   = (open_fn)0x0C37F761;
    read_fn  fn_read   = (read_fn)0x0C37F9EB;
    close_fn fn_close  = (close_fn)0x0C37EFF9;
    malloc_fn fn_malloc2 = (malloc_fn)0x0C0F24E1; /* HEAP2: 0x200B12F0 */

    int fd = fn_open(path, 1) /* NuttX O_RDONLY = 1 */;
    dbg[1] = (uint32_t)fd;
    if (fd < 0) return 10;

    void *buf = fn_malloc2(147456);
    dbg[2] = (uint32_t)buf;
    if (!buf) {
        fn_close(fd);
        return 11;
    }

    uint8_t *p = (uint8_t *)buf;
    int first_n = fn_read(fd, p, 147456);
    dbg[3] = (uint32_t)first_n;
    if (first_n <= 0) {
        fn_close(fd);
        return 12;
    }
    uint32_t total = (uint32_t)first_n;
    while (total < 147456) {
        int n = fn_read(fd, p + total, 147456 - total);
        if (n <= 0) break;
        total += (uint32_t)n;
    }
    fn_close(fd);

    volatile uint32_t *dccmvac = (volatile uint32_t *)0xE000EF68;
    volatile uint32_t *iciallu = (volatile uint32_t *)0xE000EF50;
    uint32_t addr = (uint32_t)buf & ~31u;
    uint32_t end  = ((uint32_t)buf + total + 31u) & ~31u;
    for (; addr < end; addr += 32) {
        *dccmvac = addr;
    }
    __asm__ volatile ("dsb sy" ::: "memory");
    *iciallu = 0;
    __asm__ volatile ("dsb sy\n\tisb sy" ::: "memory");

    typedef int (*app_entry_t)(uint32_t base);
    app_entry_t app = (app_entry_t)((uint32_t)buf | 1u);
    return app((uint32_t)buf);
}
