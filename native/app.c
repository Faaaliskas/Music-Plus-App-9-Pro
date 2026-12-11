#include <stdint.h>
#define DIAG_MINIMAL 0
#if DIAG_MINIMAL
typedef void *(*malloc_fn)(uint32_t size);
typedef void *(*lv_timer_create_fn)(void (*cb)(void *), uint32_t period, void *user_data);
typedef void  (*lv_timer_del_fn)(void *timer);
typedef int   (*app_install_fn)(const void *app_desc, const void *const *pages, uint32_t count);
typedef void  (*app_launcher_ev_fn)(uint32_t *ev);
#define FN_PTR(base, fn) ((void *)(((uint32_t)(base) + (uint32_t)(uintptr_t)(fn)) | 1u))
#define GET_BASE()       (*(volatile uint32_t *)0x2015E220u)

__attribute__((used, noinline, aligned(4)))
const char *get_app_title(void) {
    char *s = (char *)0x2015E240u;
    s[0]='M'; s[1]='u'; s[2]='s'; s[3]='i'; s[4]='c'; s[5]='+'; s[6]=0;
    return s;
}
__attribute__((used, noinline, aligned(4)))
int get_one(void) { return 1; }
__attribute__((used, noinline, aligned(4)))
void on_main_create(void *page, void *root) { (void)page; (void)root; }

__attribute__((used, noinline, aligned(4)))
void on_install_timer(void *t) {
    if (t) *(volatile int32_t *)((uint8_t *)t + 16) = 0;
    uint32_t base = GET_BASE();
    uint8_t *mem = (uint8_t *)((malloc_fn)0x0C0F24E1u)(0x70u + 0x3Cu + 24u);
    if (!mem) return;
    for (uint32_t i = 0; i < 0x70u + 0x3Cu + 24u; i++) mem[i] = 0;
    uint8_t *p0 = mem;
    uint8_t *ad = mem + 0x70u;
    char *pkg = (char *)(ad + 0x3Cu);
    pkg[0]='c'; pkg[1]='o'; pkg[2]='m'; pkg[3]='.'; pkg[4]='f'; pkg[5]='a';
    pkg[6]='l'; pkg[7]='i'; pkg[8]='s'; pkg[9]='k'; pkg[10]='.'; pkg[11]='m'; pkg[12]='p'; pkg[13]=0;
    *(uint32_t *)(p0 + 0x10) = 0x2C694D52u;
    *(uint32_t *)(p0 + 0x14) = (0x0050u << 16);
    *(uint32_t *)(p0 + 0x18) = 0x00000090u;
    *(uint32_t *)(p0 + 0x24) = 0x00000704u;
    *(void **)(p0 + 0x48) = FN_PTR(base, on_main_create);
    *(void **)(ad + 0x08) = pkg;
    *(void **)(ad + 0x0C) = (void *)0x2C6A21B0u;
    *(uint16_t *)(ad + 0x10) = 0x0050u;
    *(void **)(ad + 0x1C) = FN_PTR(base, get_app_title);
    *(void **)(ad + 0x28) = FN_PTR(base, get_one);
    const void *pages[1]; pages[0] = p0;
    if (((app_install_fn)0x0C44B5D1u)(ad, pages, 1u) == 0) {
        uint32_t ev[3]; ev[0] = 24u; ev[1] = 0u; ev[2] = 0x0050u;
        ((app_launcher_ev_fn)0x0C2A7E49u)(ev);
    }
}

__attribute__((section(".text.entry")))
int app_entry(uint32_t base) {
    *(volatile uint32_t *)0x2015E220u = base;
    ((lv_timer_create_fn)0x0C25CB8Du)((void (*)(void *))FN_PTR(base, on_install_timer), 50u, (void *)0);
    return 42;
}
#else
#include <stddef.h>
#include "icons_data.h"

__attribute__((used))
void *memcpy(void *dst, const void *src, size_t n) {
    volatile uint8_t *d = (volatile uint8_t *)dst;
    const uint8_t *s = (const uint8_t *)src;
    while (n--) *d++ = *s++;
    return dst;
}

typedef void *(*malloc_fn)(uint32_t size);
typedef void  (*free_fn)(void *ptr);
typedef void *(*lv_mem_alloc_fn)(uint32_t size);
typedef void *(*lv_timer_create_fn)(void (*cb)(void *), uint32_t period, void *user_data);
typedef void  (*lv_timer_del_fn)(void *timer);
typedef void *(*lv_obj_create_fn)(void *parent);
typedef void  (*lv_obj_clean_fn)(void *obj);
typedef void  (*lv_obj_add_flag_fn)(void *obj, uint32_t flag);
typedef void  (*lv_obj_clear_flag_fn)(void *obj, uint32_t flag);
typedef void  (*lv_obj_set_size_fn)(void *obj, int32_t w, int32_t h);
typedef void  (*lv_obj_set_width_fn)(void *obj, int32_t w);
typedef void  (*lv_obj_set_pos_fn)(void *obj, int32_t x, int32_t y);
typedef void  (*lv_obj_align_fn)(void *obj, uint8_t align, int32_t x_ofs, int32_t y_ofs);
typedef void  (*lv_obj_set_style_u32_fn)(void *obj, uint32_t val, uint32_t selector);
typedef void  (*lv_obj_set_scroll_u32_fn)(void *obj, uint32_t val);
typedef void *(*lv_obj_add_event_cb_fn)(void *obj, void (*cb)(void *e), uint32_t filter, void *user_data);
typedef void *(*lv_label_create_fn)(void *parent);
typedef void  (*lv_label_set_text_fn)(void *obj, const char *text);
typedef void  (*lv_label_set_long_mode_fn)(void *obj, uint32_t mode);
typedef void *(*lv_img_create_fn)(void *parent);
typedef void  (*lv_img_set_src_fn)(void *obj, const void *src);
typedef void *(*lvx_page_title_fn)(void *parent, const char *title, uint32_t type, void *cb, void *ud);
typedef void *(*lvx_sys_font_fn)(uint32_t font_id, uint32_t size);
typedef void  (*lv_indev_get_point_fn)(const void *indev, void *pt);
typedef int   (*app_install_fn)(const void *app_desc, const void *const *pages, uint32_t count);
typedef void  (*app_reg_widgets_fn)(const void *app_desc, const void *const *widgets, uint32_t count);
typedef void *(*get_widget_root_fn)(void *card);
typedef uint32_t *(*lv_ll_ins_tail_fn)(void *ll);
typedef uint32_t  (*lv_ll_get_len_fn)(void *ll);
typedef void  (*page_sel_redraw_fn)(void *root, uint32_t code);
typedef void  (*eventbus_post_fn)(uint32_t ev_id, void *data, uint32_t len);
typedef void  (*app_launcher_ev_fn)(uint32_t *ev);
typedef void  (*notify_post_fn)(void *nmsg);
typedef void *(*lvx_font_create_fn)(const char *name, uint16_t size, uint16_t style);

typedef int   (*uv_loop_init_fn)(void *loop);
typedef int   (*uv_run_fn)(void *loop, int mode);
typedef void  (*uv_req_init_fn)(void *loop, void **session_out);
typedef int   (*uv_req_create_fn)(void *req, const char *url);
typedef int   (*uv_req_set_attr_fn)(void *req, int attr, const char *val);
typedef int   (*uv_req_commit_fn)(void *session, void *req, void *cb);
typedef int   (*uv_timer_init_fn)(void *loop, void *timer);
typedef int   (*uv_timer_start_fn)(void *timer, void (*cb)(void *), uint64_t timeout, uint64_t repeat);

#define FN_PTR(base, fn) ((void *)(((uint32_t)(base) + (uint32_t)(uintptr_t)(fn)) | 1u))
#define GET_BASE()       (*(volatile uint32_t *)0x2015E220u)
#define GET_ST()         ((mp_state_t *)(uintptr_t)(*(volatile uint32_t *)0x2015E224u))
#define SET_ST(p)        (*(volatile uint32_t *)0x2015E224u = (uint32_t)(uintptr_t)(p))

#define FN_MALLOC          ((malloc_fn)0x0C0F24E1u)
#define FN_FREE            ((free_fn)0x0C0F1B01u)
#define FN_LV_MEM_ALLOC    ((lv_mem_alloc_fn)0x0C25A709u)
#define FN_LV_TIMER_CREATE ((lv_timer_create_fn)0x0C25CB8Du)
#define FN_LV_TIMER_DEL    ((lv_timer_del_fn)0x0C25CE29u)
#define FN_LV_OBJ_CREATE   ((lv_obj_create_fn)0x0C241E3Du)
#define FN_LV_OBJ_CLEAN    ((lv_obj_clean_fn)0x0C244E5Bu)
#define FN_LV_ADD_FLAG     ((lv_obj_add_flag_fn)0x0C23E8F9u)
#define FN_LV_CLEAR_FLAG   ((lv_obj_clear_flag_fn)0x0C23E96Fu)
#define FN_LV_SET_POS      ((lv_obj_set_pos_fn)0x0C23DDCBu)
#define FN_LV_SET_SIZE     ((lv_obj_set_size_fn)0x0C23DDE1u)
#define FN_LV_SET_WIDTH    ((lv_obj_set_width_fn)0x0C23BF67u)
#define FN_LV_ALIGN        ((lv_obj_align_fn)0x0C23DE6Bu)
#define FN_LV_ADD_EV       ((lv_obj_add_event_cb_fn)0x0C244F3Du)
#define FN_LV_LBL_CREATE   ((lv_label_create_fn)0x0C261661u)
#define FN_LV_LBL_TEXT     ((lv_label_set_text_fn)0x0C266C29u)
#define FN_LV_LBL_LONG     ((lv_label_set_long_mode_fn)0x0C2672F9u)
#define FN_LV_IMG_CREATE   ((lv_img_create_fn)0x0C261645u)
#define FN_LV_IMG_SET_SRC  ((lv_img_set_src_fn)0x0C2645F9u)
#define FN_LVX_PAGE_TITLE  ((lvx_page_title_fn)0x0C2781D5u)
#define FN_LVX_LBL_STYLE   ((void (*)(void *))0x0C4CEDC5u)
#define FN_LVX_FONT_CREATE ((lvx_font_create_fn)0x0C269411u)
#define FN_LVX_SYS_FONT    ((lvx_sys_font_fn)0x0C4ADC11u)
#define FN_LV_SCROLL_SNAP_Y ((lv_obj_set_scroll_u32_fn)0x0C2433D3u)
#define FN_LV_SCROLLBAR_MODE ((lv_obj_set_scroll_u32_fn)0x0C243375u)
#define FN_LV_GET_SCROLL_Y  ((int32_t (*)(const void *))0x0C2434BBu)
#define FN_LV_INDEV_GET_PT ((lv_indev_get_point_fn)0x0C23CDB5u)

#define LV_SET_BG_COLOR(o, c)     ((lv_obj_set_style_u32_fn)0x0C245D5Fu)((o), (c), 0u)
#define LV_SET_BG_OPA(o, a)       ((lv_obj_set_style_u32_fn)0x0C245D6Fu)((o), (a), 0u)
#define LV_SET_BORDER_COLOR(o, c) ((lv_obj_set_style_u32_fn)0x0C245DBFu)((o), (c), 0u)
#define LV_SET_BORDER_W(o, w)     ((lv_obj_set_style_u32_fn)0x0C245DCFu)((o), (w), 0u)
#define LV_SET_RADIUS(o, r)       ((lv_obj_set_style_u32_fn)0x0C245EBFu)((o), (r), 0u)
#define LV_SET_CLIP_CORNER(o, v)  ((void (*)(void *, uint32_t, uint32_t, uint32_t))0x0C245CAFu)((o), 23u, (v), 0u)
#define LV_SET_IMG_OPA(o, a)      ((lv_obj_set_style_u32_fn)0x0C245E1Fu)((o), (a), 0u)
#define LV_SET_TEXT_COLOR(o, c)   ((lv_obj_set_style_u32_fn)0x0C245E5Fu)((o), 0xFF000000u | (c), 0u)
#define LV_SET_TEXT_FONT(o, f)    ((lv_obj_set_style_u32_fn)0x0C245E7Fu)((o), (uint32_t)(uintptr_t)(f), 0u)
#define LV_SET_TEXT_OPA(o, a)     ((lv_obj_set_style_u32_fn)0x0C245E6Fu)((o), (a), 0u)
#define LV_SET_TEXT_ALIGN(o, a)   ((lv_obj_set_style_u32_fn)0x0C245EAFu)((o), (a), 0u)
#define LV_SET_PAD_TOP(o, v)      ((lv_obj_set_style_u32_fn)0x0C245D0Fu)((o), (v), 0u)
#define LV_SET_PAD_BOT(o, v)      ((lv_obj_set_style_u32_fn)0x0C245D1Fu)((o), (v), 0u)
#define LV_SET_PAD_LEFT(o, v)     ((lv_obj_set_style_u32_fn)0x0C245D2Fu)((o), (v), 0u)
#define LV_SET_PAD_RIGHT(o, v)    ((lv_obj_set_style_u32_fn)0x0C245D3Fu)((o), (v), 0u)

#define LV_FLAG_HIDDEN    1u
#define LV_FLAG_SCROLL    16u
#define LV_FLAG_ELASTIC   32u
#define LV_FLAG_MOMENTUM  64u
#define LV_FLAG_SCROLL_ONE 128u
#define LV_FLAG_CHAIN_VER 512u
#define LV_FLAG_SNAPPABLE 4096u
#define APP_ID_MP         0x0050u
#define RAM_ICON_SZ       (4u + 80u * 80u * 4u)
#define SLIDE_H           422

typedef struct {
    uint8_t  uv_loop[896];
    uint8_t  net_uv_timer[96];
    void    *uv_session;
    uint32_t net_tid;
    volatile uint8_t has_pending_cmd;
    char     pending_cmd[96];
    uint8_t  req_state_busy;
    uint8_t  req_cmd_busy;
    uint8_t  req_cover_busy;

    char     title[64];
    char     artist[48];
    char     hp_name[40];
    uint8_t  is_playing;
    uint8_t  is_liked;
    uint8_t  is_disliked;
    uint8_t  can_like;
    uint8_t  can_dislike;
    uint8_t  has_cover;
    uint32_t pos_ms;
    uint32_t dur_ms;
    uint32_t cover_id;
    uint32_t loaded_cover_id;
    int32_t  volume_pct;
    uint8_t  show_hp;
    uint8_t  hp_connected;
    int32_t  anc_mode;
    int32_t  left_bat;
    int32_t  right_bat;
    int32_t  case_bat;
    uint8_t  left_charging;
    uint8_t  right_charging;
    uint8_t  case_charging;
    uint8_t  is_ru;
    uint8_t  phone_connected;

    uint8_t *cover_buf;
    uint32_t cover_buf_len;
    uint32_t cover_dsc[32][3];
    uint8_t  cover_dsc_idx;

    void    *widget_card;
    void    *main_root;
    void    *scroller;
    void    *slide0;
    void    *slide1;
    void    *slide2;
    void    *slide3;
    void    *qr_modal;

    /* Slide 0 UI */
    void    *p0_img;
    void    *p0_title;
    void    *p0_title_a;
    void    *p0_title_b;
    void    *p0_artist;
    void    *p0_art_a;
    void    *p0_art_b;
    int32_t  title_scroll_x;
    int32_t  title_rest_x;
    int32_t  title_w;
    uint16_t title_pause;
    uint8_t  title_scroll_on;
    int32_t  art_scroll_x;
    int32_t  art_rest_x;
    int32_t  art_w;
    uint16_t art_pause;
    uint8_t  art_scroll_on;
    char     last_title[64];
    char     last_art[48];
    uint32_t last_disp_sec;
    uint8_t  time_sync_force;
    void    *p0_prog_fill;
    void    *p0_tcur;
    void    *p0_tdur;
    void    *p0_play_img;
    void    *p0_like_btn;
    void    *p0_like_img;
    void    *p0_dis_btn;
    void    *p0_dis_img;

    /* Slide 1 UI */
    void    *p1_vol_cap;
    void    *p1_vol_fill;
    void    *top_up_btn;
    void    *p1_vol_minus;
    void    *p1_vol_plus;
    void    *p1_vol_lbl;
    void    *p1_vol_spk;
    void    *p1_hp_sec;
    void    *p1_hp_title;
    void    *p1_anc_imgs[3];
    void    *p1_anc_lbls[3];

    /* Slide 2 UI */
    void    *p2_l_card;
    void    *p2_r_card;
    void    *p2_c_card;
    void    *p2_l_ring;
    void    *p2_r_ring;
    void    *p2_c_ring;
    void    *p2_l_pct;
    void    *p2_r_pct;
    void    *p2_c_pct;
    void    *p2_l_lbl;
    void    *p2_r_lbl;
    void    *p2_c_lbl;
    void    *p2_l_bat;
    void    *p2_r_bat;
    void    *p2_c_bat;
    uint8_t *ring_l_buf;
    uint8_t *ring_r_buf;
    uint8_t *ring_c_buf;
    uint32_t ring_l_dsc[16][3];
    uint32_t ring_r_dsc[16][3];
    uint32_t ring_c_dsc[16][3];
    uint8_t  ring_dsc_idx;
    void    *toast_box;
    void    *toast_lbl;
    uint32_t toast_ticks;
    void    *w_toast_box;
    void    *w_toast_lbl;
    uint32_t w_toast_ticks;

    /* Slide 3 UI */
    void    *p3_ru_dot;
    void    *p3_ru_in;
    void    *p3_en_dot;
    void    *p3_en_in;
    void    *p3_conn_card;
    void    *p3_conn_lbl;
    void    *p3_cred_lbl;
    void    *p3_qr_hint;
    void    *p3_qr_back;

    void    *f14;
    void    *f17;
    void    *f20;
    void    *f22;
    void    *f24;
    void    *f28;
    void    *p0_f_time;
    void    *p0_f_artist;
    void    *p0_f_title;
    uint8_t  cur_slide;

    uint32_t tick_cnt;
    uint32_t req_busy_ticks;
    uint32_t net_fail_cnt;
    int32_t  net_dbg_stage;
    int32_t  net_dbg_code;
    int32_t  cmd_dbg_stage;
    int32_t  cmd_dbg_code;
    int32_t  last_l_bat;
    int32_t  last_r_bat;
    int32_t  last_c_bat;
    uint8_t  last_hp_conn;
    uint8_t  last_l_chg;
    uint8_t  last_r_chg;
    uint8_t  last_c_chg;
    uint8_t  cover_dirty;
    uint8_t  qr_onboarding_done;
    uint8_t  qr_auto_opened;
    uint16_t qr_wait_ticks;
    uint8_t  need_ui_refresh;
    uint8_t  need_widget_refresh;
    uint8_t  need_cover_fetch;

    uint32_t icon_dsc[ICON_COUNT * 3];
    uint32_t dim_dsc[6 * 3];
    uint8_t *dim_buf;
    char     str_app_title[16];
    char     str_pkg[24];
    char     str_wname[16];
    uint8_t *preview_buf;
    uint8_t  preview_ready;
} mp_state_t;

/* ---------- Mini libc (no compiler builtins) ---------- */

static void m_memset(void *dst, uint8_t v, uint32_t n) {
    uint8_t *d = (uint8_t *)dst;
    for (uint32_t i = 0; i < n; i++) d[i] = v;
}

static void m_memcpy(void *dst, const void *src, uint32_t n) {
    uint8_t *d = (uint8_t *)dst;
    const uint8_t *s = (const uint8_t *)src;
    for (uint32_t i = 0; i < n; i++) d[i] = s[i];
}

static uint32_t m_strlen(const char *s) {
    uint32_t n = 0;
    if (!s) return 0;
    while (s[n]) n++;
    return n;
}

static uint32_t utf8_len(const char *s) {
    uint32_t c = 0;
    if (!s) return 0;
    for (uint32_t i = 0; s[i]; i++) {
        if (((uint8_t)s[i] & 0xC0u) != 0x80u) c++;
    }
    return c;
}

static uint8_t m_streq(const char *a, const char *b) {
    if (!a || !b) return 0;
    uint32_t i = 0;
    while (a[i] && b[i]) {
        if (a[i] != b[i]) return 0;
        i++;
    }
    return a[i] == b[i];
}

static int32_t est_text_px(const char *s, int32_t font_px) {
    if (!s) return 0;
    int32_t w = 0;
    for (uint32_t i = 0; s[i]; ) {
        uint8_t b = (uint8_t)s[i];
        if (b < 0x80u) {
            if (b == ' ' || b == 'i' || b == 'l' || b == 'I' || b == 'j' || b == 't' || b == 'f' || b == 'r' ||
                b == '.' || b == ',' || b == ':' || b == ';' || b == '!' || b == '\'' || b == '|' || b == '-') {
                w += (font_px * 26) / 100;
            } else if ((b >= 'A' && b <= 'Z') || (b >= '0' && b <= '9') || b == 'm' || b == 'w') {
                w += (font_px * 54) / 100;
            } else {
                w += (font_px * 44) / 100;
            }
            i++;
        } else {
            uint32_t cp = 0;
            if ((b & 0xE0u) == 0xC0u && s[i + 1]) {
                cp = ((uint32_t)(b & 0x1Fu) << 6) | ((uint32_t)s[i + 1] & 0x3Fu);
                i += 2;
            } else if ((b & 0xF0u) == 0xE0u && s[i + 1] && s[i + 2]) {
                i += 3;
            } else {
                i++;
            }
            if (cp >= 0x0410u && cp <= 0x042Fu) w += (font_px * 54) / 100;
            else w += (font_px * 46) / 100;
        }
    }
    return w;
}

static char *alloc_str(const char *s) {
    uint32_t n = m_strlen(s);
    char *p = (char *)FN_MALLOC(n + 1u);
    if (!p) return (char *)0;
    for (uint32_t i = 0; i <= n; i++) p[i] = s[i];
    return p;
}

static void m_strcpy_max(char *dst, const char *src, uint32_t max_len) {
    if (!dst || max_len == 0) return;
    uint32_t i = 0;
    if (src) {
        while (i + 1 < max_len && src[i]) {
            dst[i] = src[i];
            i++;
        }
    }
    dst[i] = 0;
}

static const char *m_find_key(const char *json, const char *key, uint32_t klen) {
    if (!json) return (const char *)0;
    for (uint32_t i = 0; json[i]; i++) {
        if (json[i] == '"' && json[i + 1]) {
            uint32_t j = 0;
            while (j < klen && json[i + 1 + j] == key[j]) j++;
            if (j == klen && json[i + 1 + j] == '"' && json[i + 2 + j] == ':') {
                const char *p = json + i + 3 + j;
                while (*p == ' ' || *p == '\t') p++;
                return p;
            }
        }
    }
    return (const char *)0;
}

static void json_get_str(const char *json, const char *key, uint32_t klen, char *out, uint32_t max_len) {
    const char *p = m_find_key(json, key, klen);
    if (!p || *p != '"') { out[0] = 0; return; }
    p++;
    uint32_t i = 0;
    while (*p && *p != '"' && i + 1 < max_len) {
        if (*p == '\\' && p[1]) {
            p++;
            if (*p == 'u' && p[1] && p[2] && p[3] && p[4]) {
                out[i++] = '?';
                p += 5;
                continue;
            }
        }
        out[i++] = *p++;
    }
    out[i] = 0;
}

static int32_t json_get_int(const char *json, const char *key, uint32_t klen, int32_t def) {
    const char *p = m_find_key(json, key, klen);
    if (!p) return def;
    int32_t neg = 0;
    if (*p == '-') { neg = 1; p++; }
    if (*p < '0' || *p > '9') return def;
    int32_t v = 0;
    while (*p >= '0' && *p <= '9') {
        v = v * 10 + (*p - '0');
        p++;
    }
    return neg ? -v : v;
}

static uint8_t json_get_bool(const char *json, const char *key, uint32_t klen, uint8_t def) {
    const char *p = m_find_key(json, key, klen);
    if (!p) return def;
    if (*p == 't') return 1;
    if (*p == 'f') return 0;
    return def;
}

static void fmt_time(uint32_t ms, char *out) {
    uint32_t sec = ms / 1000u;
    uint32_t m = sec / 60u;
    uint32_t s = sec % 60u;
    uint32_t i = 0;
    if (m >= 10u) { out[i++] = (char)('0' + (m / 10u) % 10u); }
    out[i++] = (char)('0' + (m % 10u));
    out[i++] = ':';
    out[i++] = (char)('0' + (s / 10u));
    out[i++] = (char)('0' + (s % 10u));
    out[i] = 0;
}

static void fmt_pct(int32_t v, char *out) {
    if (v < 0) { out[0] = '-'; out[1] = '-'; out[2] = 0; return; }
    if (v > 100) v = 100;
    uint32_t i = 0;
    if (v >= 100) { out[i++] = '1'; out[i++] = '0'; out[i++] = '0'; }
    else if (v >= 10) { out[i++] = (char)('0' + v / 10); out[i++] = (char)('0' + v % 10); }
    else { out[i++] = (char)('0' + v); }
    out[i++] = '%';
    out[i] = 0;
}

static void dcache_clean(const void *ptr, uint32_t len) {
    volatile uint32_t *dccmvac = (volatile uint32_t *)0xE000EF68u;
    uint32_t a = (uint32_t)(uintptr_t)ptr & ~31u;
    uint32_t end = ((uint32_t)(uintptr_t)ptr + len + 31u) & ~31u;
    for (; a < end; a += 32u) *dccmvac = a;
    __asm__ volatile ("dsb sy\n\tisb sy" ::: "memory");
}

/* ---------- LVGL Style & UI Helpers ---------- */

static void lv_zero_pad(void *o) {
    LV_SET_PAD_TOP(o, 0u);
    LV_SET_PAD_BOT(o, 0u);
    LV_SET_PAD_LEFT(o, 0u);
    LV_SET_PAD_RIGHT(o, 0u);
}

static const void *get_icon(mp_state_t *st, uint32_t idx) {
    return (const void *)&st->icon_dsc[idx * 3u];
}

static void ensure_dim_icons(mp_state_t *st) {
    if (!st || st->dim_buf) return;
    uint32_t tot = 3u * 3936u + 844u + 2u * 1032u;
    uint8_t *b = (uint8_t *)FN_MALLOC(tot);
    if (!b) return;
    uint32_t base = GET_BASE();
    const uint8_t *srcs[6];
    srcs[0] = (const uint8_t *)(uintptr_t)(base + (uint32_t)(uintptr_t)icon_raw_12);
    srcs[1] = (const uint8_t *)(uintptr_t)(base + (uint32_t)(uintptr_t)icon_raw_14);
    srcs[2] = (const uint8_t *)(uintptr_t)(base + (uint32_t)(uintptr_t)icon_raw_16);
    srcs[3] = (const uint8_t *)(uintptr_t)(base + (uint32_t)(uintptr_t)icon_raw_21);
    srcs[4] = (const uint8_t *)(uintptr_t)(base + (uint32_t)(uintptr_t)icon_raw_4);
    srcs[5] = (const uint8_t *)(uintptr_t)(base + (uint32_t)(uintptr_t)icon_raw_6);
    uint32_t szs[6]; szs[0] = 3936u; szs[1] = 3936u; szs[2] = 3936u; szs[3] = 844u; szs[4] = 1032u; szs[5] = 1032u;
    uint32_t ids[6]; ids[0] = ICON_ANC_TRANSP; ids[1] = ICON_ANC_ON; ids[2] = ICON_ANC_OFF; ids[3] = ICON_BAT_EMPTY; ids[4] = ICON_LIKE; ids[5] = ICON_DISLIKE;
    uint32_t off = 0;
    for (int k = 0; k < 6; k++) {
        uint8_t *dst = b + off;
        const uint8_t *src = srcs[k];
        uint32_t sz = szs[k];
        for (uint32_t i = 0; i < sz; i++) dst[i] = src[i];
        /* Dim 16-color BGRA palette */
        for (int p = 0; p < 16; p++) {
            uint8_t *c = dst + p * 4;
            c[0] = (uint8_t)((c[0] * 75u) / 255u);
            c[1] = (uint8_t)((c[1] * 75u) / 255u);
            c[2] = (uint8_t)((c[2] * 75u) / 255u);
        }
        st->dim_dsc[k * 3 + 0] = st->icon_dsc[ids[k] * 3 + 0];
        st->dim_dsc[k * 3 + 1] = st->icon_dsc[ids[k] * 3 + 1];
        st->dim_dsc[k * 3 + 2] = (uint32_t)(uintptr_t)dst;
        off += sz;
    }
    dcache_clean(b, tot);
    st->dim_buf = b;
}

static const void *get_dim_anc_icon(mp_state_t *st, int idx) {
    if (!st || idx < 0 || idx > 2) return (const void *)0;
    ensure_dim_icons(st);
    if (!st->dim_buf) {
        uint32_t ids[3]; ids[0] = ICON_ANC_TRANSP; ids[1] = ICON_ANC_ON; ids[2] = ICON_ANC_OFF;
        return get_icon(st, ids[idx]);
    }
    return (const void *)&st->dim_dsc[idx * 3];
}

static const void *get_dim_bat_icon(mp_state_t *st) {
    if (!st) return (const void *)0;
    ensure_dim_icons(st);
    if (!st->dim_buf) return get_icon(st, ICON_BAT_EMPTY);
    return (const void *)&st->dim_dsc[3 * 3];
}

static const void *get_dim_like_icon(mp_state_t *st) {
    if (!st) return (const void *)0;
    ensure_dim_icons(st);
    if (!st->dim_buf) return get_icon(st, ICON_LIKE);
    return (const void *)&st->dim_dsc[4 * 3];
}

static const void *get_dim_dislike_icon(mp_state_t *st) {
    if (!st) return (const void *)0;
    ensure_dim_icons(st);
    if (!st->dim_buf) return get_icon(st, ICON_DISLIKE);
    return (const void *)&st->dim_dsc[5 * 3];
}

static void *make_box(void *parent, int32_t w, int32_t h, int32_t x, int32_t y,
                      uint32_t bg, uint32_t opa, uint32_t radius) {
    void *o = FN_LV_OBJ_CREATE(parent);
    if (!o) return (void *)0;
    FN_LV_SET_SIZE(o, w, h);
    FN_LV_SET_POS(o, x, y);
    lv_zero_pad(o);
    LV_SET_BG_COLOR(o, bg);
    LV_SET_BG_OPA(o, opa);
    LV_SET_BORDER_W(o, 0u);
    LV_SET_RADIUS(o, radius);
    FN_LV_CLEAR_FLAG(o, LV_FLAG_SCROLL);
    return o;
}

static void *make_icon_btn(void *parent, mp_state_t *st, uint32_t icon_idx,
                           int32_t w, int32_t h, int32_t x, int32_t y,
                           uint32_t radius, uint32_t bg, void *cb, void **img_out) {
    void *b = make_box(parent, w, h, x, y, bg, 255u, radius);
    if (!b) return (void *)0;
    if (cb) FN_LV_ADD_EV(b, (void (*)(void *))cb, 7u, (void *)0);
    void *im = FN_LV_IMG_CREATE(b);
    if (im) {
        FN_LV_IMG_SET_SRC(im, get_icon(st, icon_idx));
        FN_LV_ALIGN(im, 9, 0, 0);
    }
    if (img_out) *img_out = im;
    return b;
}

static void ensure_fonts(mp_state_t *st) {
    if (!st || st->f14) return;
    char fn[16];
    fn[0]='M'; fn[1]='i'; fn[2]='S'; fn[3]='a'; fn[4]='n'; fn[5]='s'; fn[6]='-';
    fn[7]='M'; fn[8]='e'; fn[9]='d'; fn[10]='i'; fn[11]='u'; fn[12]='m'; fn[13]=0;
    st->f14 = FN_LVX_FONT_CREATE(fn, 22u, 400u);
    st->f17 = FN_LVX_FONT_CREATE(fn, 26u, 400u);
    st->f20 = FN_LVX_FONT_CREATE(fn, 30u, 400u);
    st->f22 = FN_LVX_FONT_CREATE(fn, 30u, 400u);
    st->f24 = FN_LVX_FONT_CREATE(fn, 34u, 400u);
    st->f28 = FN_LVX_FONT_CREATE(fn, 40u, 400u);
    st->p0_f_time   = FN_LVX_FONT_CREATE(fn, 20u, 400u);
    st->p0_f_artist = FN_LVX_FONT_CREATE(fn, 24u, 400u);
    st->p0_f_title  = FN_LVX_FONT_CREATE(fn, 30u, 400u);
}

static void *make_lbl(void *parent, const char *txt, uint8_t align, int32_t x, int32_t y, uint32_t col, void *font) {
    void *l = FN_LV_LBL_CREATE(parent);
    if (!l) return (void *)0;
    FN_LV_LBL_TEXT(l, txt);
    if (font) LV_SET_TEXT_FONT(l, font);
    else FN_LVX_LBL_STYLE(l);
    LV_SET_TEXT_COLOR(l, col);
    LV_SET_TEXT_OPA(l, 255u);
    FN_LV_ALIGN(l, align, x, y);
    return l;
}

/* ---------- Custom RAM Filesystem 'M:/icon.bin' (80x80 ARGB8888) ---------- */

__attribute__((used, noinline, aligned(4)))
void *ramfs_open(void *drv, const char *path, uint8_t mode) {
    (void)drv; (void)path; (void)mode;
    volatile uint32_t *slots = (volatile uint32_t *)0x2015E290u;
    for (uint32_t i = 0; i < 4u; i++) {
        if (slots[i] == 0xFFFFFFFFu) {
            slots[i] = 0u;
            return (void *)(uintptr_t)(0x2015E290u + i * 4u);
        }
    }
    return (void *)0;
}

__attribute__((used, noinline, aligned(4)))
int ramfs_close(void *drv, void *file_p) {
    (void)drv;
    if (file_p) *(volatile uint32_t *)file_p = 0xFFFFFFFFu;
    return 0;
}

__attribute__((used, noinline, aligned(4)))
int ramfs_read(void *drv, void *file_p, void *buf, uint32_t btr, uint32_t *br) {
    (void)drv;
    const uint8_t *src = *(const uint8_t * volatile *)0x2015E288u;
    if (!src || !file_p || !buf) { if (br) *br = 0u; return 9; }
    uint32_t pos = *(volatile uint32_t *)file_p;
    uint32_t avail = (pos < RAM_ICON_SZ) ? (RAM_ICON_SZ - pos) : 0u;
    uint32_t n = (btr < avail) ? btr : avail;
    uint8_t *dst = (uint8_t *)buf;
    for (uint32_t i = 0; i < n; i++) dst[i] = src[pos + i];
    *(volatile uint32_t *)file_p = pos + n;
    if (br) *br = n;
    return 0;
}

__attribute__((used, noinline, aligned(4)))
int ramfs_seek(void *drv, void *file_p, uint32_t pos, uint8_t whence) {
    (void)drv;
    if (!file_p) return 9;
    uint32_t cur = *(volatile uint32_t *)file_p;
    uint32_t np = cur;
    if (whence == 0u) np = pos;
    else if (whence == 1u) np = cur + pos;
    else if (whence == 2u) np = RAM_ICON_SZ;
    if (np > RAM_ICON_SZ) np = RAM_ICON_SZ;
    *(volatile uint32_t *)file_p = np;
    return 0;
}

__attribute__((used, noinline, aligned(4)))
int ramfs_tell(void *drv, void *file_p, uint32_t *pos_p) {
    (void)drv;
    if (!file_p || !pos_p) return 9;
    *pos_p = *(volatile uint32_t *)file_p;
    return 0;
}

static char *init_ram_icon_fs(uint32_t base) {
    const uint32_t W = 80u, H = 80u;
    uint8_t *bin = (uint8_t *)FN_MALLOC(RAM_ICON_SZ);
    if (!bin) return (char *)0x2C6A21B0u;

    volatile uint32_t *hdr = (volatile uint32_t *)bin;
    volatile uint32_t *pix = (volatile uint32_t *)(bin + 4u);
    hdr[0] = 5u | (W << 10) | (H << 21); /* LV_IMG_CF_TRUE_COLOR_ALPHA */

    const uint8_t *mask = (const uint8_t *)(uintptr_t)(base + (uint32_t)(uintptr_t)icon_logo_mask);
    for (uint32_t y = 0; y < H; y++) {
        int32_t dy2 = (int32_t)(2u * y) - 79;
        uint32_t r_bg = 10u + (y * 12u) / 80u;
        uint32_t g_bg = 132u - (y * 42u) / 80u;
        uint32_t b_bg = 255u - (y * 25u) / 80u;

        for (uint32_t x = 0; x < W; x++) {
            int32_t dx2 = (int32_t)(2u * x) - 79;
            int32_t d2 = dx2 * dx2 + dy2 * dy2;
            uint32_t a = 0u;
            if (d2 <= 5625) a = 255u;
            else if (d2 < 6241) a = (uint32_t)((255 * (6241 - d2)) / (6241 - 5625));

            uint32_t rr = r_bg, gg = g_bg, bb = b_bg;
            if (a > 0u) {
                uint8_t mb = mask[y * 40u + (x >> 1)];
                uint32_t fg4 = (x & 1u) ? (mb & 0x0Fu) : (mb >> 4);
                if (fg4 > 0u) {
                    uint32_t fg = (fg4 * 255u) / 15u;
                    rr = (rr * (255u - fg) + 255u * fg) / 255u;
                    gg = (gg * (255u - fg) + 255u * fg) / 255u;
                    bb = (bb * (255u - fg) + 255u * fg) / 255u;
                }
            }
            pix[y * W + x] = (a << 24) | (rr << 16) | (gg << 8) | bb;
        }
    }
    dcache_clean(bin, RAM_ICON_SZ);

    *(void * volatile *)0x2015E288u = bin;
    volatile uint32_t *slots = (volatile uint32_t *)0x2015E290u;
    for (uint32_t i = 0; i < 4u; i++) slots[i] = 0xFFFFFFFFu;

    uint8_t *drv = (uint8_t *)FN_MALLOC(48u);
    if (!drv) return (char *)0x2C6A21B0u;
    m_memset(drv, 0u, 48u);
    drv[0] = 'M';
    *(void **)(drv + 0x08) = FN_PTR(base, ramfs_open);
    *(void **)(drv + 0x0C) = FN_PTR(base, ramfs_close);
    *(void **)(drv + 0x10) = FN_PTR(base, ramfs_read);
    *(void **)(drv + 0x18) = FN_PTR(base, ramfs_seek);
    *(void **)(drv + 0x1C) = FN_PTR(base, ramfs_tell);

    uint32_t n_size = *(volatile uint32_t *)0x200C022Cu;
    uint8_t *old_head = *(uint8_t * volatile *)0x200C0230u;
    uint8_t *node = (uint8_t *)FN_MALLOC(n_size + 8u);
    if (!node) return (char *)0x2C6A21B0u;
    *(void **)node = drv;
    *(void **)(node + n_size) = (void *)0;
    *(void **)(node + n_size + 4u) = old_head;
    if (old_head) *(void **)(old_head + n_size) = node;
    *(void * volatile *)0x200C0230u = node;
    if (*(void * volatile *)0x200C0234u == (void *)0) *(void * volatile *)0x200C0234u = node;

    char p[12];
    p[0]='M'; p[1]=':'; p[2]='/'; p[3]='i'; p[4]='c'; p[5]='o'; p[6]='n';
    p[7]='.'; p[8]='b'; p[9]='i'; p[10]='n'; p[11]=0;
    char *res = alloc_str(p);
    return res ? res : (char *)0x2C6A21B0u;
}

/* ---------- HTTP Client (uv_request -> 127.0.0.1:18765) ---------- */

static void build_url_prefix(char *u) {
    u[0]='h'; u[1]='t'; u[2]='t'; u[3]='p'; u[4]=':'; u[5]='/'; u[6]='/';
    u[7]='1'; u[8]='2'; u[9]='7'; u[10]='.'; u[11]='0'; u[12]='.'; u[13]='0';
    u[14]='.'; u[15]='1'; u[16]=':'; u[17]='1'; u[18]='8'; u[19]='7'; u[20]='6';
    u[21]='5'; u[22]='/'; u[23]=0;
}

__attribute__((used, noinline, aligned(4)))
void on_http_state_done(int status, void *resp) {
    (void)status;
    mp_state_t *st = GET_ST();
    if (!st) return;
    st->req_state_busy = 0;
    st->net_dbg_stage = 4;
    if (!resp) { st->net_dbg_code = -1; st->net_fail_cnt++; if (st->net_fail_cnt >= 3u) st->phone_connected = 0; st->need_ui_refresh = 1; return; }
    if ((uint32_t)(uintptr_t)resp < 0x20000000u) { st->net_dbg_code = -2; st->net_fail_cnt++; if (st->net_fail_cnt >= 3u) st->phone_connected = 0; st->need_ui_refresh = 1; return; }
    int32_t code = *(int32_t *)((uint8_t *)resp + 0x00);
    const char *body = *(const char **)((uint8_t *)resp + 0x08);
    uint32_t blen = *(uint32_t *)((uint8_t *)resp + 0x0C);
    st->net_dbg_code = code;
    if (code != 200 || !body || blen == 0) {
        if (code == 200) st->net_dbg_code = -3;
        st->net_fail_cnt++;
        if (st->net_fail_cnt >= 3u) st->phone_connected = 0;
        st->need_ui_refresh = 1;
        return;
    }
    st->net_fail_cnt = 0;
    st->phone_connected = 1;
    st->qr_onboarding_done = 1;

    char k_title[8]; k_title[0]='t'; k_title[1]='i'; k_title[2]='t'; k_title[3]='l'; k_title[4]='e'; k_title[5]=0;
    char k_art[8]; k_art[0]='a'; k_art[1]='r'; k_art[2]='t'; k_art[3]='i'; k_art[4]='s'; k_art[5]='t'; k_art[6]=0;
    char k_play[12]; k_play[0]='i'; k_play[1]='s'; k_play[2]='P'; k_play[3]='l'; k_play[4]='a'; k_play[5]='y'; k_play[6]='i'; k_play[7]='n'; k_play[8]='g'; k_play[9]=0;
    char k_pos[12]; k_pos[0]='p'; k_pos[1]='o'; k_pos[2]='s'; k_pos[3]='i'; k_pos[4]='t'; k_pos[5]='i'; k_pos[6]='o'; k_pos[7]='n'; k_pos[8]='M'; k_pos[9]='s'; k_pos[10]=0;
    char k_dur[12]; k_dur[0]='d'; k_dur[1]='u'; k_dur[2]='r'; k_dur[3]='a'; k_dur[4]='t'; k_dur[5]='i'; k_dur[6]='o'; k_dur[7]='n'; k_dur[8]='M'; k_dur[9]='s'; k_dur[10]=0;
    char k_like[8]; k_like[0]='i'; k_like[1]='s'; k_like[2]='L'; k_like[3]='i'; k_like[4]='k'; k_like[5]='e'; k_like[6]='d'; k_like[7]=0;
    char k_dis[12]; k_dis[0]='i'; k_dis[1]='s'; k_dis[2]='D'; k_dis[3]='i'; k_dis[4]='s'; k_dis[5]='l'; k_dis[6]='i'; k_dis[7]='k'; k_dis[8]='e'; k_dis[9]='d'; k_dis[10]=0;
    char k_hcov[10]; k_hcov[0]='h'; k_hcov[1]='a'; k_hcov[2]='s'; k_hcov[3]='C'; k_hcov[4]='o'; k_hcov[5]='v'; k_hcov[6]='e'; k_hcov[7]='r'; k_hcov[8]=0;
    char k_cid[8]; k_cid[0]='c'; k_cid[1]='o'; k_cid[2]='v'; k_cid[3]='e'; k_cid[4]='r'; k_cid[5]='I'; k_cid[6]='d'; k_cid[7]=0;
    char k_vol[16]; k_vol[0]='v'; k_vol[1]='o'; k_vol[2]='l'; k_vol[3]='u'; k_vol[4]='m'; k_vol[5]='e'; k_vol[6]='P'; k_vol[7]='e'; k_vol[8]='r'; k_vol[9]='c'; k_vol[10]='e'; k_vol[11]='n'; k_vol[12]='t'; k_vol[13]=0;
    char k_shp[16]; k_shp[0]='s'; k_shp[1]='h'; k_shp[2]='o'; k_shp[3]='w'; k_shp[4]='H'; k_shp[5]='e'; k_shp[6]='a'; k_shp[7]='d'; k_shp[8]='p'; k_shp[9]='h'; k_shp[10]='o'; k_shp[11]='n'; k_shp[12]='e'; k_shp[13]='A'; k_shp[14]='n'; k_shp[15]='c';
    char k_hc[28]; k_hc[0]='i'; k_hc[1]='s'; k_hc[2]='X'; k_hc[3]='i'; k_hc[4]='a'; k_hc[5]='o'; k_hc[6]='m'; k_hc[7]='i'; k_hc[8]='H'; k_hc[9]='e'; k_hc[10]='a'; k_hc[11]='d'; k_hc[12]='p'; k_hc[13]='h'; k_hc[14]='o'; k_hc[15]='n'; k_hc[16]='e'; k_hc[17]='s'; k_hc[18]='C'; k_hc[19]='o'; k_hc[20]='n'; k_hc[21]='n'; k_hc[22]='e'; k_hc[23]='c'; k_hc[24]='t'; k_hc[25]='e'; k_hc[26]='d'; k_hc[27]=0;
    char k_hn[20]; k_hn[0]='x'; k_hn[1]='i'; k_hn[2]='a'; k_hn[3]='o'; k_hn[4]='m'; k_hn[5]='i'; k_hn[6]='H'; k_hn[7]='e'; k_hn[8]='a'; k_hn[9]='d'; k_hn[10]='p'; k_hn[11]='h'; k_hn[12]='o'; k_hn[13]='n'; k_hn[14]='e'; k_hn[15]='N'; k_hn[16]='a'; k_hn[17]='m'; k_hn[18]='e'; k_hn[19]=0;
    char k_anc[8]; k_anc[0]='a'; k_anc[1]='n'; k_anc[2]='c'; k_anc[3]='M'; k_anc[4]='o'; k_anc[5]='d'; k_anc[6]='e'; k_anc[7]=0;
    char k_lb[12]; k_lb[0]='l'; k_lb[1]='e'; k_lb[2]='f'; k_lb[3]='t'; k_lb[4]='B'; k_lb[5]='a'; k_lb[6]='t'; k_lb[7]='t'; k_lb[8]='e'; k_lb[9]='r'; k_lb[10]='y'; k_lb[11]=0;
    char k_rb[13]; k_rb[0]='r'; k_rb[1]='i'; k_rb[2]='g'; k_rb[3]='h'; k_rb[4]='t'; k_rb[5]='B'; k_rb[6]='a'; k_rb[7]='t'; k_rb[8]='t'; k_rb[9]='e'; k_rb[10]='r'; k_rb[11]='y'; k_rb[12]=0;
    char k_cb[12]; k_cb[0]='c'; k_cb[1]='a'; k_cb[2]='s'; k_cb[3]='e'; k_cb[4]='B'; k_cb[5]='a'; k_cb[6]='t'; k_cb[7]='t'; k_cb[8]='e'; k_cb[9]='r'; k_cb[10]='y'; k_cb[11]=0;
    char k_lg[6]; k_lg[0]='l'; k_lg[1]='a'; k_lg[2]='n'; k_lg[3]='g'; k_lg[4]=0;

    json_get_str(body, k_title, 5, st->title, 64);
    json_get_str(body, k_art, 6, st->artist, 48);
    uint8_t new_play = json_get_bool(body, k_play, 9, 0);
    uint32_t new_pos = (uint32_t)json_get_int(body, k_pos, 10, 0);
    st->dur_ms = (uint32_t)json_get_int(body, k_dur, 10, 0);
    if (!new_play || st->time_sync_force || new_pos > st->pos_ms + 700u || st->pos_ms > new_pos + 700u) {
        st->pos_ms = new_pos;
        st->time_sync_force = 0;
    } else if (new_pos > st->pos_ms + 150u) {
        st->pos_ms += (new_pos - st->pos_ms) / 2u;
    }
    st->is_playing = new_play;
    st->is_liked = json_get_bool(body, k_like, 7, 0);
    st->is_disliked = json_get_bool(body, k_dis, 10, 0);
    char k_hlk[14]; k_hlk[0]='h'; k_hlk[1]='a'; k_hlk[2]='s'; k_hlk[3]='L'; k_hlk[4]='i'; k_hlk[5]='k'; k_hlk[6]='e';
    k_hlk[7]='A'; k_hlk[8]='c'; k_hlk[9]='t'; k_hlk[10]='i'; k_hlk[11]='o'; k_hlk[12]='n'; k_hlk[13]=0;
    char k_hds[17]; k_hds[0]='h'; k_hds[1]='a'; k_hds[2]='s'; k_hds[3]='D'; k_hds[4]='i'; k_hds[5]='s'; k_hds[6]='l';
    k_hds[7]='i'; k_hds[8]='k'; k_hds[9]='e'; k_hds[10]='A'; k_hds[11]='c'; k_hds[12]='t'; k_hds[13]='i'; k_hds[14]='o'; k_hds[15]='n'; k_hds[16]=0;
    st->can_like = json_get_bool(body, k_hlk, 13, 1);
    st->can_dislike = json_get_bool(body, k_hds, 16, 1);
    st->has_cover = json_get_bool(body, k_hcov, 8, 0);
    st->cover_id = (uint32_t)json_get_int(body, k_cid, 7, 0);
    st->volume_pct = json_get_int(body, k_vol, 13, st->volume_pct);
    st->show_hp = json_get_bool(body, k_shp, 16, 0);
    st->hp_connected = json_get_bool(body, k_hc, 27, 0);
    json_get_str(body, k_hn, 19, st->hp_name, 40);
    st->anc_mode = json_get_int(body, k_anc, 7, st->anc_mode);
    st->left_bat = json_get_int(body, k_lb, 11, -1);
    st->right_bat = json_get_int(body, k_rb, 12, -1);
    st->case_bat = json_get_int(body, k_cb, 11, -1);
    char k_lc[14]; k_lc[0]='l'; k_lc[1]='e'; k_lc[2]='f'; k_lc[3]='t'; k_lc[4]='C'; k_lc[5]='h'; k_lc[6]='a';
    k_lc[7]='r'; k_lc[8]='g'; k_lc[9]='i'; k_lc[10]='n'; k_lc[11]='g'; k_lc[12]=0;
    char k_rc[15]; k_rc[0]='r'; k_rc[1]='i'; k_rc[2]='g'; k_rc[3]='h'; k_rc[4]='t'; k_rc[5]='C'; k_rc[6]='h';
    k_rc[7]='a'; k_rc[8]='r'; k_rc[9]='g'; k_rc[10]='i'; k_rc[11]='n'; k_rc[12]='g'; k_rc[13]=0;
    char k_cc[14]; k_cc[0]='c'; k_cc[1]='a'; k_cc[2]='s'; k_cc[3]='e'; k_cc[4]='C'; k_cc[5]='h'; k_cc[6]='a';
    k_cc[7]='r'; k_cc[8]='g'; k_cc[9]='i'; k_cc[10]='n'; k_cc[11]='g'; k_cc[12]=0;
    st->left_charging = json_get_bool(body, k_lc, 12, 0);
    st->right_charging = json_get_bool(body, k_rc, 13, 0);
    st->case_charging = json_get_bool(body, k_cc, 12, 0);

    char lbuf[8];
    json_get_str(body, k_lg, 4, lbuf, 8);
    if (lbuf[0] == 'r' && lbuf[1] == 'u') st->is_ru = 1;
    else if (lbuf[0] == 'e' && lbuf[1] == 'n') st->is_ru = 0;

    if (st->has_cover && st->cover_id != 0 && st->cover_id != st->loaded_cover_id) {
        st->need_cover_fetch = 1;
    }
    st->need_ui_refresh = 1;
    st->need_widget_refresh = 1;
}

__attribute__((used, noinline, aligned(4)))
void on_http_cover_done(int status, void *resp) {
    (void)status;
    mp_state_t *st = GET_ST();
    if (!st) return;
    st->req_cover_busy = 0;
    if (!resp || (uint32_t)(uintptr_t)resp < 0x20000000u) return;
    int32_t code = *(int32_t *)((uint8_t *)resp + 0x00);
    const uint8_t *body = *(const uint8_t **)((uint8_t *)resp + 0x08);
    uint32_t blen = *(uint32_t *)((uint8_t *)resp + 0x0C);
    if (code != 200 || !body || blen < 16) return;

    if (!st->cover_buf || st->cover_buf_len < blen) {
        if (st->cover_buf) FN_FREE(st->cover_buf);
        st->cover_buf = (uint8_t *)FN_MALLOC(blen);
        st->cover_buf_len = st->cover_buf ? blen : 0;
    }
    if (!st->cover_buf) return;
    m_memcpy(st->cover_buf, body, blen);
    *(uint32_t *)(st->cover_buf + 8) = (uint32_t)(uintptr_t)(st->cover_buf + 12);
    dcache_clean(st->cover_buf, blen);
    st->cover_dsc_idx = (st->cover_dsc_idx + 1u) & 31u;
    st->cover_dsc[st->cover_dsc_idx][0] = *(uint32_t *)(st->cover_buf + 0);
    st->cover_dsc[st->cover_dsc_idx][1] = *(uint32_t *)(st->cover_buf + 4);
    st->cover_dsc[st->cover_dsc_idx][2] = (uint32_t)(uintptr_t)(st->cover_buf + 12);
    st->loaded_cover_id = st->cover_id;
    st->cover_dirty = 1;
    st->need_ui_refresh = 1;
}

__attribute__((used, noinline, aligned(4)))
void on_http_cmd_done(int status, void *resp) {
    (void)status;
    mp_state_t *st = GET_ST();
    if (!st) return;
    st->req_cmd_busy = 0;
    st->cmd_dbg_stage = 6;
    if (!resp) { st->cmd_dbg_code = -1; st->need_ui_refresh = 1; return; }
    if ((uint32_t)(uintptr_t)resp < 0x20000000u) { st->cmd_dbg_code = -2; st->need_ui_refresh = 1; return; }
    st->cmd_dbg_code = *(int32_t *)((uint8_t *)resp + 0x00);
    st->need_ui_refresh = 1;
}

static int start_http_get(uint8_t *busy_flag, const char *path_and_query, void *cb_fn) {
    mp_state_t *st = GET_ST();
    if (!st || !st->uv_session || *busy_flag) return -3;
    uint8_t *req_buf = (uint8_t *)FN_MALLOC(96u);
    if (!req_buf) return -4;
    char url[96];
    build_url_prefix(url);
    uint32_t p = m_strlen(url);
    m_strcpy_max(url + p, path_and_query, 96u - p);

    if (((uv_req_create_fn)0x0C110849u)(req_buf, url) != 0) {
        FN_FREE(req_buf);
        return -1;
    }
    ((uv_req_set_attr_fn)0x0C110BE5u)(req_buf, 0, (const char *)0);
    *busy_flag = 1;
    if (((uv_req_commit_fn)0x0C11088Du)(st->uv_session, req_buf, cb_fn) != 0) {
        *busy_flag = 0;
        FN_FREE(req_buf);
        return -2;
    }
    return 0;
}

static void send_cmd(const char *action, const char *extra) {
    mp_state_t *st = GET_ST();
    if (!st) return;
    char q[96];
    q[0]='c'; q[1]='m'; q[2]='d'; q[3]='?'; q[4]='c'; q[5]='l'; q[6]='i'; q[7]='e';
    q[8]='n'; q[9]='t'; q[10]='='; q[11]='n'; q[12]='a'; q[13]='t'; q[14]='i';
    q[15]='v'; q[16]='e'; q[17]='&'; q[18]='a'; q[19]='c'; q[20]='t'; q[21]='i';
    q[22]='o'; q[23]='n'; q[24]='='; q[25]=0;
    uint32_t p = 25;
    m_strcpy_max(q + p, action, 96u - p);
    p = m_strlen(q);
    if (extra) {
        m_strcpy_max(q + p, extra, 96u - p);
        p = m_strlen(q);
    }
    if (p + 14u < 96u) {
        q[p++] = '&'; q[p++] = 't'; q[p++] = '=';
        char tmp[12];
        int32_t n = 0;
        uint32_t v = st->tick_cnt;
        if (v == 0) tmp[n++] = '0';
        else { while (v > 0 && n < 10) { tmp[n++] = (char)('0' + (v % 10u)); v /= 10u; } }
        while (n > 0) q[p++] = tmp[--n];
        q[p] = 0;
    }
    m_strcpy_max(st->pending_cmd, q, 96u);
    st->cmd_dbg_stage = 1;
    st->has_pending_cmd = 1u;
}

/* ---------- Battery Ring Renderer (116x116 INDEXED_2BIT with round caps) ---------- */

static int32_t int_atan2_deg(int32_t dy, int32_t dx) {
    if (dx == 0 && dy == 0) return 0;
    int32_t ax = dx < 0 ? -dx : dx;
    int32_t ay = dy < 0 ? -dy : dy;
    int32_t deg;
    if (ax >= ay) deg = (ay * 45) / ax;
    else deg = 90 - (ax * 45) / ay;
    if (dx >= 0 && dy >= 0) return deg;
    if (dx < 0 && dy >= 0)  return 180 - deg;
    if (dx < 0 && dy < 0)   return 180 + deg;
    return 360 - deg;
}

static int32_t bhaskara_sin_q10(int32_t deg) {
    deg = ((deg % 360) + 360) % 360;
    int32_t sign = 1;
    if (deg > 180) { deg -= 180; sign = -1; }
    int32_t p = deg * (180 - deg);
    int32_t s = (4096 * p) / (40500 - p);
    return sign * s;
}

static uint32_t lerp_argb(uint32_t bg, uint32_t fg, uint32_t num, uint32_t den) {
    uint32_t br = (bg >> 16) & 0xFFu, bgc = (bg >> 8) & 0xFFu, bb = bg & 0xFFu;
    uint32_t fr = (fg >> 16) & 0xFFu, fgc = (fg >> 8) & 0xFFu, fb = fg & 0xFFu;
    uint32_t r = br + ((fr - br) * num) / den;
    uint32_t g = bgc + ((fgc - bgc) * num) / den;
    uint32_t b = bb + ((fb - bb) * num) / den;
    return 0xFF000000u | (r << 16) | (g << 8) | b;
}

static void draw_bat_ring(uint8_t *buf, int32_t pct, uint8_t connected) {
    uint32_t hdr = 9u | (132u << 10) | (132u << 21);
    *(uint32_t *)(buf + 0) = hdr;
    *(uint32_t *)(buf + 4) = 64u + 66u * 132u;
    *(uint32_t *)(buf + 8) = (uint32_t)(uintptr_t)(buf + 12);
    uint32_t *pal = (uint32_t *)(buf + 12);
    uint32_t card_bg = connected ? 0xFF242426u : 0xFF141416u;
    uint32_t trk_col = connected ? 0xFF3E3E42u : 0xFF28282Cu;
    uint32_t fil_col = connected ? 0xFFFFFFFFu : 0xFF28282Cu;
    pal[0] = 0x00000000u;
    for (uint32_t i = 1; i <= 7; i++) pal[i] = lerp_argb(card_bg, trk_col, i, 7u);
    for (uint32_t i = 1; i <= 8; i++) pal[7 + i] = lerp_argb(card_bg, fil_col, i, 8u);

    if (!connected || pct < 0) pct = 0;
    if (pct > 100) pct = 100;
    int32_t fill_deg = (pct * 270) / 100;
    /* Work in 4x subpixel coordinates (center = 66*4 = 264, r_mid = 59*4 = 236, half_w = 5*4 = 20) */
    int32_t s_cx = 264 + (236 * bhaskara_sin_q10(135 + 90)) / 1024;
    int32_t s_cy = 264 + (236 * bhaskara_sin_q10(135)) / 1024;
    int32_t e_cx = 264 + (236 * bhaskara_sin_q10(45 + 90)) / 1024;
    int32_t e_cy = 264 + (236 * bhaskara_sin_q10(45)) / 1024;
    int32_t tip_a = (135 + fill_deg) % 360;
    int32_t t_cx = 264 + (236 * bhaskara_sin_q10(tip_a + 90)) / 1024;
    int32_t t_cy = 264 + (236 * bhaskara_sin_q10(tip_a)) / 1024;

    uint8_t *px = buf + 76;
    for (int32_t y = 0; y < 132; y++) {
        for (int32_t xb = 0; xb < 66; xb++) {
            uint8_t packed = 0;
            for (int32_t sub = 0; sub < 2; sub++) {
                int32_t x = xb * 2 + sub;
                int32_t trk_hits = 0;
                int32_t fil_hits = 0;
                for (int32_t sy = 0; sy < 4; sy++) {
                    int32_t py = y * 4 + sy;
                    int32_t dy = py - 264;
                    for (int32_t sx = 0; sx < 4; sx++) {
                        int32_t px4 = x * 4 + sx;
                        int32_t dx = px4 - 264;
                        int32_t d2 = dx * dx + dy * dy;
                        uint8_t c = 0u;
                        if (d2 >= 216 * 216 && d2 <= 256 * 256) {
                            int32_t a = int_atan2_deg(dy, dx);
                            int32_t rel = (a - 135 + 360) % 360;
                            if (rel <= 270) c = (pct > 0 && rel <= fill_deg) ? 2u : 1u;
                        }
                        if ((px4 - s_cx)*(px4 - s_cx) + (py - s_cy)*(py - s_cy) <= 400) {
                            if (pct > 0) c = 2u; else if (c == 0u) c = 1u;
                        }
                        if ((px4 - e_cx)*(px4 - e_cx) + (py - e_cy)*(py - e_cy) <= 400 && c != 2u) {
                            c = (pct >= 100) ? 2u : 1u;
                        }
                        if (pct > 0 && (px4 - t_cx)*(px4 - t_cx) + (py - t_cy)*(py - t_cy) <= 400) c = 2u;
                        if (c == 2u) fil_hits++;
                        else if (c == 1u) trk_hits++;
                    }
                }
                uint8_t idx = 0u;
                if (fil_hits > 0 && fil_hits >= trk_hits) {
                    idx = (uint8_t)(7 + ((fil_hits + 1) / 2));
                    if (idx > 15u) idx = 15u;
                } else if (trk_hits > 0) {
                    idx = (uint8_t)((trk_hits * 7 + 8) / 16);
                    if (idx < 1u) idx = 1u;
                    if (idx > 7u) idx = 7u;
                }
                packed |= (uint8_t)(idx << (sub == 0 ? 4 : 0));
            }
            px[y * 66 + xb] = packed;
        }
    }
    dcache_clean(buf, 12u + 64u + 66u * 132u);
}

static uint32_t bat_icon_for_pct(int32_t pct, uint8_t connected, uint8_t charging) {
    if (!connected || pct < 0) return ICON_BAT_EMPTY;
    if (charging) {
        if (pct <= 20) return ICON_BAT_CHARGE_RED;
        if (pct <= 50) return ICON_BAT_CHARGE_YELLOW;
        if (pct <= 80) return ICON_BAT_CHARGE_75;
        return ICON_BAT_CHARGE_GREEN;
    }
    if (pct <= 20) return ICON_BAT_RED;
    if (pct <= 50) return ICON_BAT_YELLOW;
    if (pct <= 80) return ICON_BAT_GREEN_75;
    return ICON_BAT_GREEN;
}

/* ---------- UI Refresh ---------- */

static void refresh_ui(mp_state_t *st) {
    if (!st || !st->main_root) return;

    /* Slide 0: Player */
    if (st->p0_img) {
        if (st->has_cover && st->cover_buf && st->loaded_cover_id == st->cover_id) {
            if (st->cover_dirty) {
                st->cover_dirty = 0;
                FN_LV_IMG_SET_SRC(st->p0_img, get_icon(st, ICON_COVER_PH));
            }
            FN_LV_IMG_SET_SRC(st->p0_img, &st->cover_dsc[st->cover_dsc_idx]);
        } else {
            FN_LV_IMG_SET_SRC(st->p0_img, get_icon(st, ICON_COVER_PH));
        }
    }
    if (st->p0_title_a && st->p0_title_b) {
        const char *ts;
        char t_def[8];
        if (st->title[0]) {
            ts = st->title;
        } else {
            t_def[0]='M'; t_def[1]='u'; t_def[2]='s'; t_def[3]='i'; t_def[4]='c'; t_def[5]='+'; t_def[6]=0;
            ts = t_def;
        }
        if (!m_streq(ts, st->last_title)) {
            m_strcpy_max(st->last_title, ts, 64u);
            FN_LV_LBL_TEXT(st->p0_title_a, ts);
            FN_LV_LBL_TEXT(st->p0_title_b, ts);
            int32_t tw = est_text_px(ts, 30);
            if (tw >= 286) {
                st->title_scroll_on = 1u;
                st->title_w = tw;
                st->title_rest_x = (tw < 316) ? ((316 - tw) / 2) : 0;
                st->title_scroll_x = st->title_rest_x;
                st->title_pause = 30u;
                FN_LV_CLEAR_FLAG(st->p0_title_b, LV_FLAG_HIDDEN);
                FN_LV_ALIGN(st->p0_title_a, 7, st->title_scroll_x, 0);
                FN_LV_ALIGN(st->p0_title_b, 7, st->title_scroll_x + tw + 72, 0);
            } else {
                st->title_scroll_on = 0u;
                FN_LV_ADD_FLAG(st->p0_title_b, LV_FLAG_HIDDEN);
                FN_LV_ALIGN(st->p0_title_a, 9, 0, 0);
            }
        }
    }
    if (st->p0_art_a && st->p0_art_b) {
        const char *as;
        char a_def[36];
        if (st->artist[0]) {
            as = st->artist;
        } else if (st->is_ru) {
            /* "Ожидание музыки..." */
            a_def[0]=(char)0xD0; a_def[1]=(char)0x9E; a_def[2]=(char)0xD0; a_def[3]=(char)0xB6; a_def[4]=(char)0xD0; a_def[5]=(char)0xB8;
            a_def[6]=(char)0xD0; a_def[7]=(char)0xB4; a_def[8]=(char)0xD0; a_def[9]=(char)0xB0; a_def[10]=(char)0xD0; a_def[11]=(char)0xBD;
            a_def[12]=(char)0xD0; a_def[13]=(char)0xB8; a_def[14]=(char)0xD0; a_def[15]=(char)0xB5; a_def[16]=' ';
            a_def[17]=(char)0xD0; a_def[18]=(char)0xBC; a_def[19]=(char)0xD1; a_def[20]=(char)0x83; a_def[21]=(char)0xD0; a_def[22]=(char)0xB7;
            a_def[23]=(char)0xD1; a_def[24]=(char)0x8B; a_def[25]=(char)0xD0; a_def[26]=(char)0xBA; a_def[27]=(char)0xD0; a_def[28]=(char)0xB8;
            a_def[29]='.'; a_def[30]='.'; a_def[31]='.'; a_def[32]=0;
            as = a_def;
        } else {
            a_def[0]='W'; a_def[1]='a'; a_def[2]='i'; a_def[3]='t'; a_def[4]='i'; a_def[5]='n'; a_def[6]='g'; a_def[7]=' ';
            a_def[8]='f'; a_def[9]='o'; a_def[10]='r'; a_def[11]=' '; a_def[12]='m'; a_def[13]='u'; a_def[14]='s'; a_def[15]='i';
            a_def[16]='c'; a_def[17]='.'; a_def[18]='.'; a_def[19]='.'; a_def[20]=0;
            as = a_def;
        }
        if (!m_streq(as, st->last_art)) {
            m_strcpy_max(st->last_art, as, 48u);
            FN_LV_LBL_TEXT(st->p0_art_a, as);
            FN_LV_LBL_TEXT(st->p0_art_b, as);
            int32_t aw = est_text_px(as, 24);
            if (aw >= 284) {
                st->art_scroll_on = 1u;
                st->art_w = aw;
                st->art_rest_x = (aw < 310) ? ((310 - aw) / 2) : 0;
                st->art_scroll_x = st->art_rest_x;
                st->art_pause = 30u;
                FN_LV_CLEAR_FLAG(st->p0_art_b, LV_FLAG_HIDDEN);
                FN_LV_ALIGN(st->p0_art_a, 7, st->art_scroll_x, 0);
                FN_LV_ALIGN(st->p0_art_b, 7, st->art_scroll_x + aw + 64, 0);
            } else {
                st->art_scroll_on = 0u;
                FN_LV_ADD_FLAG(st->p0_art_b, LV_FLAG_HIDDEN);
                FN_LV_ALIGN(st->p0_art_a, 9, 0, 0);
            }
        }
    }
    st->last_disp_sec = st->pos_ms / 1000u;
    if (st->p0_prog_fill) {
        int32_t pw = 8;
        if (st->dur_ms > 0) {
            pw = (int32_t)((st->pos_ms * 308u) / st->dur_ms);
            if (pw < 8) pw = 8;
            if (pw > 308) pw = 308;
        }
        FN_LV_SET_SIZE(st->p0_prog_fill, pw, 10);
    }
    char tbuf[12];
    if (st->p0_tcur) { fmt_time(st->pos_ms, tbuf); FN_LV_LBL_TEXT(st->p0_tcur, tbuf); }
    if (st->p0_tdur) { fmt_time(st->dur_ms, tbuf); FN_LV_LBL_TEXT(st->p0_tdur, tbuf); }
    if (st->p0_play_img) FN_LV_IMG_SET_SRC(st->p0_play_img, get_icon(st, st->is_playing ? ICON_PAUSE : ICON_PLAY));
    if (st->p0_like_btn) LV_SET_BG_COLOR(st->p0_like_btn, st->can_like ? 0x242426u : 0x141416u);
    if (st->p0_like_img) FN_LV_IMG_SET_SRC(st->p0_like_img, st->can_like ? get_icon(st, st->is_liked ? ICON_LIKE_ACTIVE : ICON_LIKE) : get_dim_like_icon(st));
    if (st->p0_dis_btn)  LV_SET_BG_COLOR(st->p0_dis_btn,  st->can_dislike ? 0x242426u : 0x141416u);
    if (st->p0_dis_img)  FN_LV_IMG_SET_SRC(st->p0_dis_img,  st->can_dislike ? get_icon(st, st->is_disliked ? ICON_DISLIKE_ACTIVE : ICON_DISLIKE) : get_dim_dislike_icon(st));

    /* Slide 1: Volume & Earbuds ANC */
    int32_t v = st->volume_pct;
    if (v < 0) v = 0;
    if (v > 100) v = 100;
    int32_t cap_h = st->show_hp ? 180 : 310;
    int32_t cap_y = st->show_hp ? 32 : 54;
    int32_t btn_y = cap_y + (cap_h - 68) / 2;
    if (st->p1_vol_minus) FN_LV_SET_POS(st->p1_vol_minus, 20, btn_y);
    if (st->p1_vol_plus)  FN_LV_SET_POS(st->p1_vol_plus, 248, btn_y);
    if (st->p1_vol_cap) {
        FN_LV_SET_SIZE(st->p1_vol_cap, 116, cap_h);
        FN_LV_SET_POS(st->p1_vol_cap, 110, cap_y);
    }
    int32_t max_fh = cap_h;
    int32_t fh = (v * max_fh) / 100;
    if (st->p1_vol_fill) {
        if (fh <= 2) {
            FN_LV_ADD_FLAG(st->p1_vol_fill, LV_FLAG_HIDDEN);
        } else {
            FN_LV_CLEAR_FLAG(st->p1_vol_fill, LV_FLAG_HIDDEN);
            FN_LV_SET_SIZE(st->p1_vol_fill, 116, fh);
            FN_LV_SET_POS(st->p1_vol_fill, 0, cap_h - fh);
            LV_SET_RADIUS(st->p1_vol_fill, 0u);
        }
    }
    if (st->p1_vol_lbl) {
        fmt_pct(v, tbuf);
        FN_LV_LBL_TEXT(st->p1_vol_lbl, tbuf);
        int32_t dark_thr = st->show_hp ? 86 : 94;
        LV_SET_TEXT_COLOR(st->p1_vol_lbl, (v >= dark_thr) ? 0x1C1C1Eu : 0xF2F2F7u);
        FN_LV_ALIGN(st->p1_vol_lbl, 9, 0, -(cap_h / 2) + 22);
    }
    if (st->p1_vol_spk) {
        FN_LV_IMG_SET_SRC(st->p1_vol_spk, get_icon(st, (v >= 15) ? ICON_SPEAKER_DARK : ICON_SPEAKER));
        FN_LV_ALIGN(st->p1_vol_spk, 9, 0, (cap_h / 2) - 28);
    }
    if (st->p1_hp_sec) {
        if (st->show_hp) {
            FN_LV_CLEAR_FLAG(st->p1_hp_sec, LV_FLAG_HIDDEN);
            FN_LV_SET_POS(st->p1_hp_sec, 0, 224);
            FN_LV_SET_SIZE(st->p1_hp_sec, 336, 178);
        } else {
            FN_LV_ADD_FLAG(st->p1_hp_sec, LV_FLAG_HIDDEN);
        }
    }
    if (st->show_hp) {
        if (st->p1_hp_title) {
            if (st->hp_connected && st->hp_name[0]) {
                FN_LV_LBL_TEXT(st->p1_hp_title, st->hp_name);
            } else if (st->hp_connected) {
                char hb[12]; hb[0]='X'; hb[1]='i'; hb[2]='a'; hb[3]='o'; hb[4]='m'; hb[5]='i'; hb[6]=' '; hb[7]='B'; hb[8]='u'; hb[9]='d'; hb[10]='s'; hb[11]=0;
                FN_LV_LBL_TEXT(st->p1_hp_title, hb);
            } else if (st->is_ru) {
                /* "Наушники не подключены" */
                char nh[46];
                nh[0]=(char)0xD0; nh[1]=(char)0x9D; nh[2]=(char)0xD0; nh[3]=(char)0xB0; nh[4]=(char)0xD1; nh[5]=(char)0x83;
                nh[6]=(char)0xD1; nh[7]=(char)0x88; nh[8]=(char)0xD0; nh[9]=(char)0xBD; nh[10]=(char)0xD0; nh[11]=(char)0xB8;
                nh[12]=(char)0xD0; nh[13]=(char)0xBA; nh[14]=(char)0xD0; nh[15]=(char)0xB8; nh[16]=' ';
                nh[17]=(char)0xD0; nh[18]=(char)0xBD; nh[19]=(char)0xD0; nh[20]=(char)0xB5; nh[21]=' ';
                nh[22]=(char)0xD0; nh[23]=(char)0xBF; nh[24]=(char)0xD0; nh[25]=(char)0xBE; nh[26]=(char)0xD0; nh[27]=(char)0xB4;
                nh[28]=(char)0xD0; nh[29]=(char)0xBA; nh[30]=(char)0xD0; nh[31]=(char)0xBB; nh[32]=(char)0xD1; nh[33]=(char)0x8E;
                nh[34]=(char)0xD1; nh[35]=(char)0x87; nh[36]=(char)0xD0; nh[37]=(char)0xB5; nh[38]=(char)0xD0; nh[39]=(char)0xBD;
                nh[40]=(char)0xD1; nh[41]=(char)0x8B; nh[42]=0;
                FN_LV_LBL_TEXT(st->p1_hp_title, nh);
            } else {
                char nh[16]; nh[0]='N'; nh[1]='o'; nh[2]=' '; nh[3]='h'; nh[4]='e'; nh[5]='a'; nh[6]='d'; nh[7]='p'; nh[8]='h'; nh[9]='o'; nh[10]='n'; nh[11]='e'; nh[12]='s'; nh[13]=0;
                FN_LV_LBL_TEXT(st->p1_hp_title, nh);
            }
            LV_SET_TEXT_COLOR(st->p1_hp_title, st->hp_connected ? 0xFFFFFFu : 0x6E6E73u);
        }
        uint32_t norm_ic[3]; norm_ic[0] = ICON_ANC_TRANSP; norm_ic[1] = ICON_ANC_ON; norm_ic[2] = ICON_ANC_OFF;
        uint32_t act_ic[3];  act_ic[0]  = ICON_ANC_TRANSP_ACT; act_ic[1] = ICON_ANC_ON_ACT; act_ic[2] = ICON_ANC_OFF_ACT;
        for (int i = 0; i < 3; i++) {
            int32_t mode = (i == 0) ? 2 : (i == 1 ? 1 : 0);
            uint8_t active = st->hp_connected && (st->anc_mode == mode);
            if (st->p1_anc_imgs[i]) {
                FN_LV_IMG_SET_SRC(st->p1_anc_imgs[i], st->hp_connected ? get_icon(st, active ? act_ic[i] : norm_ic[i]) : get_dim_anc_icon(st, i));
                LV_SET_IMG_OPA(st->p1_anc_imgs[i], st->hp_connected ? 255u : 140u);
            }
            if (st->p1_anc_lbls[i]) {
                char lb[20];
                if (st->is_ru) {
                    if (i == 0) {
                        /* "Прозр." */
                        lb[0]=(char)0xD0; lb[1]=(char)0x9F; lb[2]=(char)0xD1; lb[3]=(char)0x80; lb[4]=(char)0xD0; lb[5]=(char)0xBE;
                        lb[6]=(char)0xD0; lb[7]=(char)0xB7; lb[8]=(char)0xD1; lb[9]=(char)0x80; lb[10]='.'; lb[11]=0;
                    } else if (i == 1) {
                        lb[0]=(char)0xD0; lb[1]=(char)0xA8; lb[2]=(char)0xD1; lb[3]=(char)0x83; lb[4]=(char)0xD0; lb[5]=(char)0xBC;
                        lb[6]=(char)0xD0; lb[7]=(char)0xBE; lb[8]=(char)0xD0; lb[9]=(char)0xB4; lb[10]=(char)0xD0; lb[11]=(char)0xB0;
                        lb[12]=(char)0xD0; lb[13]=(char)0xB2; lb[14]=0;
                    } else {
                        lb[0]=(char)0xD0; lb[1]=(char)0x9E; lb[2]=(char)0xD1; lb[3]=(char)0x82; lb[4]=(char)0xD0; lb[5]=(char)0xBA;
                        lb[6]=(char)0xD0; lb[7]=(char)0xBB; lb[8]='.'; lb[9]=0;
                    }
                } else {
                    if (i == 0) { lb[0]='T'; lb[1]='r'; lb[2]='a'; lb[3]='n'; lb[4]='s'; lb[5]='p'; lb[6]='.'; lb[7]=0; }
                    else if (i == 1) { lb[0]='A'; lb[1]='N'; lb[2]='C'; lb[3]=0; }
                    else { lb[0]='O'; lb[1]='f'; lb[2]='f'; lb[3]=0; }
                }
                FN_LV_LBL_TEXT(st->p1_anc_lbls[i], lb);
                LV_SET_TEXT_COLOR(st->p1_anc_lbls[i], !st->hp_connected ? 0x4A4A4Eu : (active ? 0xFFFFFFu : 0x8E8E93u));
            }
        }
    }

    /* Vertical snap-scroll positions */
    if (st->slide0) FN_LV_SET_POS(st->slide0, 0, 0);
    if (st->slide1) FN_LV_SET_POS(st->slide1, 0, SLIDE_H);
    if (st->slide2) {
        if (st->show_hp) {
            FN_LV_CLEAR_FLAG(st->slide2, LV_FLAG_HIDDEN);
            FN_LV_ADD_FLAG(st->slide2, LV_FLAG_SNAPPABLE);
            FN_LV_SET_POS(st->slide2, 0, SLIDE_H * 2);
        } else {
            FN_LV_ADD_FLAG(st->slide2, LV_FLAG_HIDDEN);
            FN_LV_CLEAR_FLAG(st->slide2, LV_FLAG_SNAPPABLE);
        }
    }
    if (st->slide3) FN_LV_SET_POS(st->slide3, 0, SLIDE_H * (st->show_hp ? 3 : 2));
    if (st->show_hp) {
        char b[8];
        if (!st->ring_l_buf) {
            uint32_t rsz = 12u + 64u + 66u * 132u;
            uint8_t *rb = (uint8_t *)FN_MALLOC(rsz * 3u);
            if (rb) {
                st->ring_l_buf = rb;
                st->ring_r_buf = rb + rsz;
                st->ring_c_buf = rb + rsz * 2u;
            }
        }
        if (st->ring_l_buf) {
            uint8_t rings_dirty = (st->last_l_bat != st->left_bat || st->last_r_bat != st->right_bat ||
                                   st->last_c_bat != st->case_bat || st->last_hp_conn != st->hp_connected);
            if (rings_dirty) {
                st->last_l_bat = st->left_bat;
                st->last_r_bat = st->right_bat;
                st->last_c_bat = st->case_bat;
                st->last_hp_conn = st->hp_connected;
                draw_bat_ring(st->ring_l_buf, st->left_bat, st->hp_connected);
                draw_bat_ring(st->ring_r_buf, st->right_bat, st->hp_connected);
                draw_bat_ring(st->ring_c_buf, st->case_bat, st->hp_connected);
                st->ring_dsc_idx = (st->ring_dsc_idx + 1u) & 15u;
                uint8_t ri = st->ring_dsc_idx;
                st->ring_l_dsc[ri][0] = *(uint32_t *)(st->ring_l_buf + 0);
                st->ring_l_dsc[ri][1] = *(uint32_t *)(st->ring_l_buf + 4);
                st->ring_l_dsc[ri][2] = (uint32_t)(uintptr_t)(st->ring_l_buf + 12);
                st->ring_r_dsc[ri][0] = *(uint32_t *)(st->ring_r_buf + 0);
                st->ring_r_dsc[ri][1] = *(uint32_t *)(st->ring_r_buf + 4);
                st->ring_r_dsc[ri][2] = (uint32_t)(uintptr_t)(st->ring_r_buf + 12);
                st->ring_c_dsc[ri][0] = *(uint32_t *)(st->ring_c_buf + 0);
                st->ring_c_dsc[ri][1] = *(uint32_t *)(st->ring_c_buf + 4);
                st->ring_c_dsc[ri][2] = (uint32_t)(uintptr_t)(st->ring_c_buf + 12);
                if (st->p2_l_ring) FN_LV_IMG_SET_SRC(st->p2_l_ring, &st->ring_l_dsc[ri]);
                if (st->p2_r_ring) FN_LV_IMG_SET_SRC(st->p2_r_ring, &st->ring_r_dsc[ri]);
                if (st->p2_c_ring) FN_LV_IMG_SET_SRC(st->p2_c_ring, &st->ring_c_dsc[ri]);
            }
        }
        if (st->p2_l_bat) {
            FN_LV_IMG_SET_SRC(st->p2_l_bat, st->hp_connected ? get_icon(st, bat_icon_for_pct(st->left_bat, st->hp_connected, st->left_charging)) : get_dim_bat_icon(st));
            LV_SET_IMG_OPA(st->p2_l_bat, st->hp_connected ? 255u : 140u);
        }
        if (st->p2_r_bat) {
            FN_LV_IMG_SET_SRC(st->p2_r_bat, st->hp_connected ? get_icon(st, bat_icon_for_pct(st->right_bat, st->hp_connected, st->right_charging)) : get_dim_bat_icon(st));
            LV_SET_IMG_OPA(st->p2_r_bat, st->hp_connected ? 255u : 140u);
        }
        if (st->p2_c_bat) {
            FN_LV_IMG_SET_SRC(st->p2_c_bat, st->hp_connected ? get_icon(st, bat_icon_for_pct(st->case_bat, st->hp_connected, st->case_charging)) : get_dim_bat_icon(st));
            LV_SET_IMG_OPA(st->p2_c_bat, st->hp_connected ? 255u : 140u);
        }
        uint32_t card_bg = st->hp_connected ? 0x242426u : 0x141416u;
        if (st->p2_l_card) LV_SET_BG_COLOR(st->p2_l_card, card_bg);
        if (st->p2_r_card) LV_SET_BG_COLOR(st->p2_r_card, card_bg);
        if (st->p2_c_card) LV_SET_BG_COLOR(st->p2_c_card, card_bg);
        uint32_t pct_col_l = !st->hp_connected ? 0x4A4A4Eu : (st->left_bat >= 0 ? 0xFFFFFFu : 0x6E6E73u);
        uint32_t pct_col_r = !st->hp_connected ? 0x4A4A4Eu : (st->right_bat >= 0 ? 0xFFFFFFu : 0x6E6E73u);
        uint32_t pct_col_c = !st->hp_connected ? 0x4A4A4Eu : (st->case_bat >= 0 ? 0xFFFFFFu : 0x6E6E73u);
        if (st->p2_l_pct) { fmt_pct(st->left_bat, b);  FN_LV_LBL_TEXT(st->p2_l_pct, b); LV_SET_TEXT_COLOR(st->p2_l_pct, pct_col_l); }
        if (st->p2_r_pct) { fmt_pct(st->right_bat, b); FN_LV_LBL_TEXT(st->p2_r_pct, b); LV_SET_TEXT_COLOR(st->p2_r_pct, pct_col_r); }
        if (st->p2_c_pct) { fmt_pct(st->case_bat, b);  FN_LV_LBL_TEXT(st->p2_c_pct, b); LV_SET_TEXT_COLOR(st->p2_c_pct, pct_col_c); }
        if (st->p2_l_lbl) {
            char t[4];
            if (st->is_ru) { t[0]=(char)0xD0; t[1]=(char)0x9B; t[2]=0; } else { t[0]='L'; t[1]=0; }
            FN_LV_LBL_TEXT(st->p2_l_lbl, t);
            LV_SET_TEXT_COLOR(st->p2_l_lbl, pct_col_l);
        }
        if (st->p2_r_lbl) {
            char t[4];
            if (st->is_ru) { t[0]=(char)0xD0; t[1]=(char)0x9F; t[2]=0; } else { t[0]='R'; t[1]=0; }
            FN_LV_LBL_TEXT(st->p2_r_lbl, t);
            LV_SET_TEXT_COLOR(st->p2_r_lbl, pct_col_r);
        }
        if (st->p2_c_lbl) {
            char t[10];
            if (st->is_ru) {
                t[0]=(char)0xD0; t[1]=(char)0x9A; t[2]=(char)0xD0; t[3]=(char)0xB5;
                t[4]=(char)0xD0; t[5]=(char)0xB9; t[6]=(char)0xD1; t[7]=(char)0x81; t[8]=0;
            } else {
                t[0]='C'; t[1]='a'; t[2]='s'; t[3]='e'; t[4]=0;
            }
            FN_LV_LBL_TEXT(st->p2_c_lbl, t);
            LV_SET_TEXT_COLOR(st->p2_c_lbl, pct_col_c);
        }
    }

    /* Slide 3: Settings */
    if (st->p3_ru_dot) LV_SET_BG_COLOR(st->p3_ru_dot, st->is_ru ? 0x0A84FFu : 0x5A5A60u);
    if (st->p3_ru_in)  LV_SET_BG_OPA(st->p3_ru_in, st->is_ru ? 255u : 0u);
    if (st->p3_en_dot) LV_SET_BG_COLOR(st->p3_en_dot, st->is_ru ? 0x5A5A60u : 0x0A84FFu);
    if (st->p3_en_in)  LV_SET_BG_OPA(st->p3_en_in, st->is_ru ? 0u : 255u);
    if (st->p3_conn_card && st->p3_conn_lbl) {
        if (st->phone_connected) {
            LV_SET_BG_COLOR(st->p3_conn_card, 0x10351Eu);
            LV_SET_BORDER_COLOR(st->p3_conn_card, 0x20693Bu);
            if (st->is_ru) {
                /* "Подключено" */
                char t[22];
                t[0]=(char)0xD0; t[1]=(char)0x9F; t[2]=(char)0xD0; t[3]=(char)0xBE; t[4]=(char)0xD0; t[5]=(char)0xB4;
                t[6]=(char)0xD0; t[7]=(char)0xBA; t[8]=(char)0xD0; t[9]=(char)0xBB; t[10]=(char)0xD1; t[11]=(char)0x8E;
                t[12]=(char)0xD1; t[13]=(char)0x87; t[14]=(char)0xD0; t[15]=(char)0xB5; t[16]=(char)0xD0; t[17]=(char)0xBD;
                t[18]=(char)0xD0; t[19]=(char)0xBE; t[20]=0;
                FN_LV_LBL_TEXT(st->p3_conn_lbl, t);
            } else {
                char t[12]; t[0]='C'; t[1]='o'; t[2]='n'; t[3]='n'; t[4]='e'; t[5]='c'; t[6]='t'; t[7]='e'; t[8]='d'; t[9]=0;
                FN_LV_LBL_TEXT(st->p3_conn_lbl, t);
            }
        } else {
            LV_SET_BG_COLOR(st->p3_conn_card, 0x381216u);
            LV_SET_BORDER_COLOR(st->p3_conn_card, 0x7D252Du);
            if (st->is_ru) {
                /* "Нет подключения" */
                char t[32];
                t[0]=(char)0xD0; t[1]=(char)0x9D; t[2]=(char)0xD0; t[3]=(char)0xB5; t[4]=(char)0xD1; t[5]=(char)0x82; t[6]=' ';
                t[7]=(char)0xD0; t[8]=(char)0xBF; t[9]=(char)0xD0; t[10]=(char)0xBE; t[11]=(char)0xD0; t[12]=(char)0xB4;
                t[13]=(char)0xD0; t[14]=(char)0xBA; t[15]=(char)0xD0; t[16]=(char)0xBB; t[17]=(char)0xD1; t[18]=(char)0x8E;
                t[19]=(char)0xD1; t[20]=(char)0x87; t[21]=(char)0xD0; t[22]=(char)0xB5; t[23]=(char)0xD0; t[24]=(char)0xBD;
                t[25]=(char)0xD0; t[26]=(char)0xB8; t[27]=(char)0xD1; t[28]=(char)0x8F; t[29]=0;
                FN_LV_LBL_TEXT(st->p3_conn_lbl, t);
            } else {
                char t[16]; t[0]='N'; t[1]='o'; t[2]=' '; t[3]='c'; t[4]='o'; t[5]='n'; t[6]='n'; t[7]='e'; t[8]='c'; t[9]='t'; t[10]='i'; t[11]='o'; t[12]='n'; t[13]=0;
                FN_LV_LBL_TEXT(st->p3_conn_lbl, t);
            }
        }
    }
    if (st->p3_cred_lbl) {
        if (st->is_ru) {
            /* "Сделано visEXE" */
            char t[24];
            t[0]=(char)0xD0; t[1]=(char)0xA1; t[2]=(char)0xD0; t[3]=(char)0xB4; t[4]=(char)0xD0; t[5]=(char)0xB5;
            t[6]=(char)0xD0; t[7]=(char)0xBB; t[8]=(char)0xD0; t[9]=(char)0xB0; t[10]=(char)0xD0; t[11]=(char)0xBD;
            t[12]=(char)0xD0; t[13]=(char)0xBE; t[14]=' ';
            t[15]='v'; t[16]='i'; t[17]='s'; t[18]='E'; t[19]='X'; t[20]='E'; t[21]=0;
            FN_LV_LBL_TEXT(st->p3_cred_lbl, t);
        } else {
            char t[20];
            t[0]='C'; t[1]='r'; t[2]='e'; t[3]='a'; t[4]='t'; t[5]='e'; t[6]='d'; t[7]=' ';
            t[8]='b'; t[9]='y'; t[10]=' '; t[11]='v'; t[12]='i'; t[13]='s'; t[14]='E'; t[15]='X'; t[16]='E'; t[17]=0;
            FN_LV_LBL_TEXT(st->p3_cred_lbl, t);
        }
    }
    if (st->p3_qr_hint) {
        if (st->is_ru) {
            /* "Ссылка на скачивание компаньона и приложения для часов" */
            volatile char h[108];
            h[0]=(char)0xD0; h[1]=(char)0xA1; h[2]=(char)0xD1; h[3]=(char)0x81; h[4]=(char)0xD1; h[5]=(char)0x8B;
            h[6]=(char)0xD0; h[7]=(char)0xBB; h[8]=(char)0xD0; h[9]=(char)0xBA; h[10]=(char)0xD0; h[11]=(char)0xB0;
            h[12]=' '; h[13]=(char)0xD0; h[14]=(char)0xBD; h[15]=(char)0xD0; h[16]=(char)0xB0; h[17]=' ';
            h[18]=(char)0xD1; h[19]=(char)0x81; h[20]=(char)0xD0; h[21]=(char)0xBA; h[22]=(char)0xD0; h[23]=(char)0xB0;
            h[24]=(char)0xD1; h[25]=(char)0x87; h[26]=(char)0xD0; h[27]=(char)0xB8; h[28]=(char)0xD0; h[29]=(char)0xB2;
            h[30]=(char)0xD0; h[31]=(char)0xB0; h[32]=(char)0xD0; h[33]=(char)0xBD; h[34]=(char)0xD0; h[35]=(char)0xB8;
            h[36]=(char)0xD0; h[37]=(char)0xB5; h[38]=' '; h[39]=(char)0xD0; h[40]=(char)0xBA; h[41]=(char)0xD0;
            h[42]=(char)0xBE; h[43]=(char)0xD0; h[44]=(char)0xBC; h[45]=(char)0xD0; h[46]=(char)0xBF; h[47]=(char)0xD0;
            h[48]=(char)0xB0; h[49]=(char)0xD0; h[50]=(char)0xBD; h[51]=(char)0xD1; h[52]=(char)0x8C; h[53]=(char)0xD0;
            h[54]=(char)0xBE; h[55]=(char)0xD0; h[56]=(char)0xBD; h[57]=(char)0xD0; h[58]=(char)0xB0; h[59]=' ';
            h[60]=(char)0xD0; h[61]=(char)0xB8; h[62]=' '; h[63]=(char)0xD0; h[64]=(char)0xBF; h[65]=(char)0xD1;
            h[66]=(char)0x80; h[67]=(char)0xD0; h[68]=(char)0xB8; h[69]=(char)0xD0; h[70]=(char)0xBB; h[71]=(char)0xD0;
            h[72]=(char)0xBE; h[73]=(char)0xD0; h[74]=(char)0xB6; h[75]=(char)0xD0; h[76]=(char)0xB5; h[77]=(char)0xD0;
            h[78]=(char)0xBD; h[79]=(char)0xD0; h[80]=(char)0xB8; h[81]=(char)0xD1; h[82]=(char)0x8F; h[83]=' ';
            h[84]=(char)0xD0; h[85]=(char)0xB4; h[86]=(char)0xD0; h[87]=(char)0xBB; h[88]=(char)0xD1; h[89]=(char)0x8F;
            h[90]=' '; h[91]=(char)0xD1; h[92]=(char)0x87; h[93]=(char)0xD0; h[94]=(char)0xB0; h[95]=(char)0xD1;
            h[96]=(char)0x81; h[97]=(char)0xD0; h[98]=(char)0xBE; h[99]=(char)0xD0; h[100]=(char)0xB2; h[101]=0;
            FN_LV_LBL_TEXT(st->p3_qr_hint, (const char *)h);
        } else {
            char h[48];
            h[0]='D'; h[1]='o'; h[2]='w'; h[3]='n'; h[4]='l'; h[5]='o'; h[6]='a'; h[7]='d'; h[8]=' ';
            h[9]='l'; h[10]='i'; h[11]='n'; h[12]='k'; h[13]=' '; h[14]='f'; h[15]='o'; h[16]='r'; h[17]=' ';
            h[18]='c'; h[19]='o'; h[20]='m'; h[21]='p'; h[22]='a'; h[23]='n'; h[24]='i'; h[25]='o'; h[26]='n'; h[27]=' ';
            h[28]='a'; h[29]='n'; h[30]='d'; h[31]=' '; h[32]='w'; h[33]='a'; h[34]='t'; h[35]='c'; h[36]='h'; h[37]=' ';
            h[38]='a'; h[39]='p'; h[40]='p'; h[41]=0;
            FN_LV_LBL_TEXT(st->p3_qr_hint, h);
        }
    }
    if (st->p3_qr_back) {
        if (st->is_ru) {
            volatile char b[12];
            b[0]=(char)0xD0; b[1]=(char)0x9D; b[2]=(char)0xD0; b[3]=(char)0xB0; b[4]=(char)0xD0; b[5]=(char)0xB7;
            b[6]=(char)0xD0; b[7]=(char)0xB0; b[8]=(char)0xD0; b[9]=(char)0xB4; b[10]=0;
            FN_LV_LBL_TEXT(st->p3_qr_back, (const char *)b);
        } else {
            volatile char b[6];
            b[0]='B'; b[1]='a'; b[2]='c'; b[3]='k'; b[4]=0;
            FN_LV_LBL_TEXT(st->p3_qr_back, (const char *)b);
        }
    }
}

/* ---------- Widget (unchanged visual look + 2px border + 3-layer corner fix) ---------- */

static void render_widget_content(mp_state_t *st, void *card);

static void vibrate_click(void) {
    uint32_t vib[3];
    vib[0] = 2u;
    vib[1] = 0u;
    vib[2] = 0u;
    ((void (*)(const void *))0x0C4602CDu)(vib);
}

__attribute__((used, noinline, aligned(4)))
void on_w_open_app(void *e) {
    (void)e;
    vibrate_click();
    uint8_t req[44];
    m_memset(req, 0, sizeof(req));
    *(uint32_t *)(req + 0x04) = (APP_ID_MP << 16);
    ((void (*)(void *))0x0C44C6DDu)(req);
}

static void show_hp_toast(mp_state_t *st) {
    if (!st) return;
    char msg[56];
    if (st->is_ru) {
        /* "Наушники Xiaomi не подключены" */
        msg[0]=(char)0xD0; msg[1]=(char)0x9D; msg[2]=(char)0xD0; msg[3]=(char)0xB0; msg[4]=(char)0xD1; msg[5]=(char)0x83;
        msg[6]=(char)0xD1; msg[7]=(char)0x88; msg[8]=(char)0xD0; msg[9]=(char)0xBD; msg[10]=(char)0xD0; msg[11]=(char)0xB8;
        msg[12]=(char)0xD0; msg[13]=(char)0xBA; msg[14]=(char)0xD0; msg[15]=(char)0xB8; msg[16]=' ';
        msg[17]='X'; msg[18]='i'; msg[19]='a'; msg[20]='o'; msg[21]='m'; msg[22]='i'; msg[23]=' ';
        msg[24]=(char)0xD0; msg[25]=(char)0xBD; msg[26]=(char)0xD0; msg[27]=(char)0xB5; msg[28]=' ';
        msg[29]=(char)0xD0; msg[30]=(char)0xBF; msg[31]=(char)0xD0; msg[32]=(char)0xBE; msg[33]=(char)0xD0; msg[34]=(char)0xB4;
        msg[35]=(char)0xD0; msg[36]=(char)0xBA; msg[37]=(char)0xD0; msg[38]=(char)0xBB; msg[39]=(char)0xD1; msg[40]=(char)0x8E;
        msg[41]=(char)0xD1; msg[42]=(char)0x87; msg[43]=(char)0xD0; msg[44]=(char)0xB5; msg[45]=(char)0xD0; msg[46]=(char)0xBD;
        msg[47]=(char)0xD1; msg[48]=(char)0x8B; msg[49]=0;
    } else {
        msg[0]='X'; msg[1]='i'; msg[2]='a'; msg[3]='o'; msg[4]='m'; msg[5]='i'; msg[6]=' ';
        msg[7]='h'; msg[8]='e'; msg[9]='a'; msg[10]='d'; msg[11]='p'; msg[12]='h'; msg[13]='o'; msg[14]='n'; msg[15]='e'; msg[16]='s'; msg[17]=' ';
        msg[18]='n'; msg[19]='o'; msg[20]='t'; msg[21]=' '; msg[22]='c'; msg[23]='o'; msg[24]='n'; msg[25]='n'; msg[26]='e'; msg[27]='c'; msg[28]='t'; msg[29]='e'; msg[30]='d'; msg[31]=0;
    }
    if (st->main_root && st->toast_box && st->toast_lbl) {
        FN_LV_LBL_TEXT(st->toast_lbl, msg);
        FN_LV_CLEAR_FLAG(st->toast_box, LV_FLAG_HIDDEN);
        st->toast_ticks = 40u;
    } else if (st->widget_card) {
        void *content = ((get_widget_root_fn)0x0C27310Du)(st->widget_card);
        if (!content) return;
        ensure_fonts(st);
        if (!st->w_toast_box) {
            st->w_toast_box = make_box(content, 296, 52, 10, 64, 0x2C2C2Eu, 215u, 26u);
            if (st->w_toast_box) {
                LV_SET_BORDER_W(st->w_toast_box, 1u);
                LV_SET_BORDER_COLOR(st->w_toast_box, 0x48484Au);
                st->w_toast_lbl = make_lbl(st->w_toast_box, msg, 9, 0, 0, 0xFFFFFFu, st->f14);
                if (st->w_toast_lbl) {
                    FN_LV_SET_WIDTH(st->w_toast_lbl, 276);
                    LV_SET_TEXT_ALIGN(st->w_toast_lbl, 2u);
                }
            }
        } else {
            if (st->w_toast_lbl) FN_LV_LBL_TEXT(st->w_toast_lbl, msg);
            FN_LV_CLEAR_FLAG(st->w_toast_box, LV_FLAG_HIDDEN);
        }
        st->w_toast_ticks = 40u;
    }
}

__attribute__((used, noinline, aligned(4)))
void on_w_anc_transp(void *e) {
    (void)e;
    vibrate_click();
    mp_state_t *st = GET_ST();
    if (!st) return;
    if (!st->hp_connected) { show_hp_toast(st); return; }
    st->anc_mode = 2;
    refresh_ui(st);
    if (st->widget_card) render_widget_content(st, st->widget_card);
    char a[14]; a[0]='S'; a[1]='E'; a[2]='T'; a[3]='_'; a[4]='A'; a[5]='N'; a[6]='C'; a[7]='_'; a[8]='M'; a[9]='O'; a[10]='D'; a[11]='E'; a[12]=0;
    char x[8]; x[0]='&'; x[1]='m'; x[2]='o'; x[3]='d'; x[4]='e'; x[5]='='; x[6]='2'; x[7]=0;
    send_cmd(a, x);
}

__attribute__((used, noinline, aligned(4)))
void on_w_anc_on(void *e) {
    (void)e;
    vibrate_click();
    mp_state_t *st = GET_ST();
    if (!st) return;
    if (!st->hp_connected) { show_hp_toast(st); return; }
    st->anc_mode = 1;
    refresh_ui(st);
    if (st->widget_card) render_widget_content(st, st->widget_card);
    char a[14]; a[0]='S'; a[1]='E'; a[2]='T'; a[3]='_'; a[4]='A'; a[5]='N'; a[6]='C'; a[7]='_'; a[8]='M'; a[9]='O'; a[10]='D'; a[11]='E'; a[12]=0;
    char x[8]; x[0]='&'; x[1]='m'; x[2]='o'; x[3]='d'; x[4]='e'; x[5]='='; x[6]='1'; x[7]=0;
    send_cmd(a, x);
}

__attribute__((used, noinline, aligned(4)))
void on_w_anc_off(void *e) {
    (void)e;
    vibrate_click();
    mp_state_t *st = GET_ST();
    if (!st) return;
    if (!st->hp_connected) { show_hp_toast(st); return; }
    st->anc_mode = 0;
    refresh_ui(st);
    if (st->widget_card) render_widget_content(st, st->widget_card);
    char a[14]; a[0]='S'; a[1]='E'; a[2]='T'; a[3]='_'; a[4]='A'; a[5]='N'; a[6]='C'; a[7]='_'; a[8]='M'; a[9]='O'; a[10]='D'; a[11]='E'; a[12]=0;
    char x[8]; x[0]='&'; x[1]='m'; x[2]='o'; x[3]='d'; x[4]='e'; x[5]='='; x[6]='0'; x[7]=0;
    send_cmd(a, x);
}

static void render_widget_content(mp_state_t *st, void *card) {
    if (!card) return;
    void *content = ((get_widget_root_fn)0x0C27310Du)(card);
    if (!content) return;
    if (st) { st->w_toast_box = (void *)0; st->w_toast_lbl = (void *)0; st->w_toast_ticks = 0u; }
    FN_LV_OBJ_CLEAN(content);

    /* Critical 3-layer corner fix per SKILL.md */
    void *slot  = *(void **)((uint8_t *)card + 4);
    void *c_par = *(void **)((uint8_t *)content + 4);
    if (slot)  { LV_SET_BG_COLOR(slot,  0x000000u); LV_SET_BG_OPA(slot,  255u); LV_SET_BORDER_W(slot,  0u); LV_SET_RADIUS(slot,  0u); }
    if (c_par) { LV_SET_BG_COLOR(c_par, 0x000000u); LV_SET_BG_OPA(c_par, 255u); LV_SET_BORDER_W(c_par, 0u); LV_SET_RADIUS(c_par, 0u); }
    LV_SET_BG_COLOR(card, 0x000000u); LV_SET_BG_OPA(card, 255u); LV_SET_BORDER_W(card, 0u); LV_SET_RADIUS(card, 0u); lv_zero_pad(card);

    /* Dark card with rounded 44px corners and subtle 2px border */
    LV_SET_BG_COLOR(content, 0x1C1C1Eu);
    LV_SET_BG_OPA(content, 255u);
    LV_SET_RADIUS(content, 44u);
    LV_SET_BORDER_W(content, 2u);
    LV_SET_BORDER_COLOR(content, 0x3A3A3Cu);
    lv_zero_pad(content);
    FN_LV_CLEAR_FLAG(content, LV_FLAG_SCROLL);

    uint32_t base = GET_BASE();
    ensure_fonts(st);

    char title_buf[32];
    if (st && st->hp_connected && st->hp_name[0]) {
        m_strcpy_max(title_buf, st->hp_name, 32);
    } else if (st && st->hp_connected) {
        title_buf[0]='X'; title_buf[1]='i'; title_buf[2]='a'; title_buf[3]='o'; title_buf[4]='m';
        title_buf[5]='i'; title_buf[6]=' '; title_buf[7]='B'; title_buf[8]='u'; title_buf[9]='d';
        title_buf[10]='s'; title_buf[11]=0;
    } else if (st && st->is_ru) {
        /* "Нет наушников" */
        title_buf[0]=(char)0xD0; title_buf[1]=(char)0x9D; title_buf[2]=(char)0xD0; title_buf[3]=(char)0xB5;
        title_buf[4]=(char)0xD1; title_buf[5]=(char)0x82; title_buf[6]=' ';
        title_buf[7]=(char)0xD0; title_buf[8]=(char)0xBD; title_buf[9]=(char)0xD0; title_buf[10]=(char)0xB0;
        title_buf[11]=(char)0xD1; title_buf[12]=(char)0x83; title_buf[13]=(char)0xD1; title_buf[14]=(char)0x88;
        title_buf[15]=(char)0xD0; title_buf[16]=(char)0xBD; title_buf[17]=(char)0xD0; title_buf[18]=(char)0xB8;
        title_buf[19]=(char)0xD0; title_buf[20]=(char)0xBA; title_buf[21]=(char)0xD0; title_buf[22]=(char)0xBE;
        title_buf[23]=(char)0xD0; title_buf[24]=(char)0xB2; title_buf[25]=0;
    } else {
        title_buf[0]='N'; title_buf[1]='o'; title_buf[2]=' '; title_buf[3]='h'; title_buf[4]='e';
        title_buf[5]='a'; title_buf[6]='d'; title_buf[7]='p'; title_buf[8]='h'; title_buf[9]='o';
        title_buf[10]='n'; title_buf[11]='e'; title_buf[12]='s'; title_buf[13]=0;
    }

    void *hdr = make_box(content, 280, 32, 23, 14, 0x1C1C1Eu, 0u, 0u);
    if (hdr) {
        FN_LV_ADD_EV(hdr, (void (*)(void *))FN_PTR(base, on_w_open_app), 7u, (void *)0);
        void *hl = make_lbl(hdr, title_buf, 9, 0, 0, (st && st->hp_connected) ? 0xFFFFFFu : 0xB8B8BEu, st ? st->f20 : (void *)0);
        if (hl) {
            FN_LV_SET_WIDTH(hl, 272);
            LV_SET_TEXT_ALIGN(hl, 2u);
            FN_LV_LBL_LONG(hl, 4u);
        }
    }

    uint8_t conn = (st && st->hp_connected) ? 1 : 0;
    int32_t cur = st ? st->anc_mode : 0;
    uint32_t norm_ic[3]; norm_ic[0] = ICON_ANC_TRANSP; norm_ic[1] = ICON_ANC_ON; norm_ic[2] = ICON_ANC_OFF;
    uint32_t act_ic[3];  act_ic[0]  = ICON_ANC_TRANSP_ACT; act_ic[1] = ICON_ANC_ON_ACT; act_ic[2] = ICON_ANC_OFF_ACT;

    for (int i = 0; i < 3; i++) {
        int32_t mode = (i == 0) ? 2 : (i == 1 ? 1 : 0);
        int32_t sx = (i == 0) ? 14 : (i == 1 ? 115 : 216);
        void *cb = (i == 0) ? FN_PTR(base, on_w_anc_transp)
                 : (i == 1 ? FN_PTR(base, on_w_anc_on) : FN_PTR(base, on_w_anc_off));
        uint8_t active = conn && (cur == mode);

        void *slot_btn = make_box(content, 96, 132, sx, 52, 0x1C1C1Eu, 0u, 16u);
        if (slot_btn) {
            FN_LV_ADD_EV(slot_btn, (void (*)(void *))cb, 7u, (void *)0);
            if (st) {
                void *im = FN_LV_IMG_CREATE(slot_btn);
                if (im) {
                    FN_LV_IMG_SET_SRC(im, conn ? get_icon(st, active ? act_ic[i] : norm_ic[i]) : get_dim_anc_icon(st, i));
                    LV_SET_IMG_OPA(im, conn ? 255u : 140u);
                    FN_LV_ALIGN(im, 9, 0, -14);
                }
            }
            char txt[20];
            if (st && st->is_ru) {
                if (i == 0) {
                    /* "Прозр." */
                    txt[0]=(char)0xD0; txt[1]=(char)0x9F; txt[2]=(char)0xD1; txt[3]=(char)0x80; txt[4]=(char)0xD0; txt[5]=(char)0xBE;
                    txt[6]=(char)0xD0; txt[7]=(char)0xB7; txt[8]=(char)0xD1; txt[9]=(char)0x80; txt[10]='.'; txt[11]=0;
                } else if (i == 1) {
                    txt[0]=(char)0xD0; txt[1]=(char)0xA8; txt[2]=(char)0xD1; txt[3]=(char)0x83; txt[4]=(char)0xD0; txt[5]=(char)0xBC;
                    txt[6]=(char)0xD0; txt[7]=(char)0xBE; txt[8]=(char)0xD0; txt[9]=(char)0xB4; txt[10]=(char)0xD0; txt[11]=(char)0xB0;
                    txt[12]=(char)0xD0; txt[13]=(char)0xB2; txt[14]=0;
                } else {
                    txt[0]=(char)0xD0; txt[1]=(char)0x9E; txt[2]=(char)0xD1; txt[3]=(char)0x82; txt[4]=(char)0xD0; txt[5]=(char)0xBA;
                    txt[6]=(char)0xD0; txt[7]=(char)0xBB; txt[8]='.'; txt[9]=0;
                }
            } else {
                if (i == 0) { txt[0]='T'; txt[1]='r'; txt[2]='a'; txt[3]='n'; txt[4]='s'; txt[5]='p'; txt[6]='.'; txt[7]=0; }
                else if (i == 1) { txt[0]='A'; txt[1]='N'; txt[2]='C'; txt[3]=0; }
                else { txt[0]='O'; txt[1]='f'; txt[2]='f'; txt[3]=0; }
            }
            void *wl = make_lbl(slot_btn, txt, 5, 0, -6, !conn ? 0x4A4A4Eu : (active ? 0xFFFFFFu : 0xD0D0D6u), st ? st->f14 : (void *)0);
            if (wl) {
                FN_LV_SET_WIDTH(wl, 92);
                LV_SET_TEXT_ALIGN(wl, 2u);
                FN_LV_LBL_LONG(wl, 4u);
            }
        }
    }
}

__attribute__((used, noinline, aligned(4)))
void on_widget_update(void *wdesc, void *card, uint32_t layout_id) {
    (void)wdesc; (void)layout_id;
    mp_state_t *st = GET_ST();
    if (st) st->widget_card = card;
    render_widget_content(st, card);
}

__attribute__((used, noinline, aligned(4)))
void on_widget_noop(void *wdesc, void *card, uint32_t layout_id) { (void)wdesc; (void)card; (void)layout_id; }

__attribute__((used, noinline, aligned(4)))
const char *get_widget_name(uint32_t layout_id) {
    (void)layout_id;
    mp_state_t *st = GET_ST();
    if (st) {
        st->str_wname[0]='M'; st->str_wname[1]='u'; st->str_wname[2]='s'; st->str_wname[3]='i';
        st->str_wname[4]='c'; st->str_wname[5]='+'; st->str_wname[6]=' '; st->str_wname[7]='A';
        st->str_wname[8]='N'; st->str_wname[9]='C'; st->str_wname[10]=0;
        return st->str_wname;
    }
    char *s = (char *)0x2015E260u;
    s[0]='M'; s[1]='u'; s[2]='s'; s[3]='i'; s[4]='c'; s[5]='+'; s[6]=0;
    return s;
}

__attribute__((used, noinline, aligned(4)))
const void *get_widget_preview(void *wdesc) {
    (void)wdesc;
    mp_state_t *st = GET_ST();
    if (!st) return (const void *)0;
    if (!st->preview_ready) {
        if (!st->preview_buf) {
            st->preview_buf = (uint8_t *)FN_MALLOC(12u + 16u + 76u * 193u);
            if (!st->preview_buf) return (const void *)0;
        }
        uint8_t *buf = st->preview_buf;
        uint32_t hdr = 8u | (304u << 10) | (193u << 21);
        *(uint32_t *)(buf + 0) = hdr;
        *(uint32_t *)(buf + 4) = 16u + 76u * 193u;
        *(uint32_t *)(buf + 8) = (uint32_t)(uintptr_t)(buf + 12);
        uint32_t *pal = (uint32_t *)(buf + 12);
        pal[0] = 0x00000000u;
        pal[1] = 0xFF1C1C1Eu;
        pal[2] = 0xFF3A3A3Cu;
        pal[3] = 0xFF0A84FFu;
        uint8_t *px = buf + 28;
        const int32_t R = 36, R2 = R * R;
        for (int32_t y = 0; y < 193; y++) {
            for (int32_t xb = 0; xb < 76; xb++) {
                uint8_t packed = 0;
                for (int32_t sub = 0; sub < 4; sub++) {
                    int32_t x = xb * 4 + sub;
                    uint8_t c = 1u;
                    int32_t dx = 0, dy = 0;
                    if (x < R && y < R) { dx = R - 1 - x; dy = R - 1 - y; }
                    else if (x >= 304 - R && y < R) { dx = x - (304 - R); dy = R - 1 - y; }
                    else if (x < R && y >= 193 - R) { dx = R - 1 - x; dy = y - (193 - R); }
                    else if (x >= 304 - R && y >= 193 - R) { dx = x - (304 - R); dy = y - (193 - R); }
                    if (dx * dx + dy * dy > R2) c = 0u;
                    else if (x < 2 || x >= 302 || y < 2 || y >= 191 || dx * dx + dy * dy > (R - 2) * (R - 2)) c = 2u;
                    else if (y >= 24 && y < 38 && x >= 82 && x < 222) c = 2u;
                    else {
                        int32_t cy = 104;
                        int32_t cxs[3]; cxs[0] = 62; cxs[1] = 152; cxs[2] = 242;
                        for (int k = 0; k < 3; k++) {
                            int32_t ox = x - cxs[k], oy = y - cy;
                            if (ox * ox + oy * oy <= 30 * 30) c = (k == 1) ? 3u : 2u;
                        }
                    }
                    packed |= (uint8_t)(c << (6 - sub * 2));
                }
                px[y * 76 + xb] = packed;
            }
        }
        dcache_clean(buf, 12u + 16u + 76u * 193u);
        st->preview_ready = 1;
    }
    return (const void *)st->preview_buf;
}

/* ---------- Button & Modal Callbacks ---------- */

__attribute__((used, noinline, aligned(4)))
void on_btn_play(void *e) {
    (void)e;
    vibrate_click();
    mp_state_t *st = GET_ST();
    if (st) { st->is_playing = !st->is_playing; refresh_ui(st); }
    char a[12]; a[0]='P'; a[1]='L'; a[2]='A'; a[3]='Y'; a[4]='_'; a[5]='P'; a[6]='A'; a[7]='U'; a[8]='S'; a[9]='E'; a[10]=0;
    send_cmd(a, (const char *)0);
}
__attribute__((used, noinline, aligned(4))) void on_btn_next(void *e)    { (void)e; vibrate_click(); mp_state_t *st = GET_ST(); if (st) st->time_sync_force = 1; char a[6]; a[0]='N'; a[1]='E'; a[2]='X'; a[3]='T'; a[4]=0; send_cmd(a, (const char *)0); }
__attribute__((used, noinline, aligned(4))) void on_btn_prev(void *e)    { (void)e; vibrate_click(); mp_state_t *st = GET_ST(); if (st) st->time_sync_force = 1; char a[6]; a[0]='P'; a[1]='R'; a[2]='E'; a[3]='V'; a[4]=0; send_cmd(a, (const char *)0); }
__attribute__((used, noinline, aligned(4)))
void on_btn_like(void *e) {
    (void)e;
    mp_state_t *st = GET_ST();
    if (!st || !st->can_like) return;
    vibrate_click();
    st->is_liked = !st->is_liked; if (st->is_liked) st->is_disliked = 0; refresh_ui(st);
    char a[6]; a[0]='L'; a[1]='I'; a[2]='K'; a[3]='E'; a[4]=0; send_cmd(a, (const char *)0);
}
__attribute__((used, noinline, aligned(4)))
void on_btn_dislike(void *e) {
    (void)e;
    mp_state_t *st = GET_ST();
    if (!st || !st->can_dislike) return;
    vibrate_click();
    st->is_disliked = !st->is_disliked; if (st->is_disliked) st->is_liked = 0; refresh_ui(st);
    char a[8]; a[0]='D'; a[1]='I'; a[2]='S'; a[3]='L'; a[4]='I'; a[5]='K'; a[6]='E'; a[7]=0; send_cmd(a, (const char *)0);
}
__attribute__((used, noinline, aligned(4)))
void on_btn_voldown(void *e) {
    (void)e;
    vibrate_click();
    mp_state_t *st = GET_ST();
    if (st) {
        int32_t idx = (st->volume_pct * 15 + 50) / 100 - 1;
        if (idx < 0) idx = 0;
        st->volume_pct = (idx * 100 + 7) / 15;
        refresh_ui(st);
    }
    char a[12]; a[0]='V'; a[1]='O'; a[2]='L'; a[3]='U'; a[4]='M'; a[5]='E'; a[6]='_'; a[7]='D'; a[8]='O'; a[9]='W'; a[10]='N'; a[11]=0; send_cmd(a, (const char *)0);
}
__attribute__((used, noinline, aligned(4)))
void on_btn_volup(void *e) {
    (void)e;
    vibrate_click();
    mp_state_t *st = GET_ST();
    if (st) {
        int32_t idx = (st->volume_pct * 15 + 50) / 100 + 1;
        if (idx > 15) idx = 15;
        st->volume_pct = (idx * 100 + 7) / 15;
        refresh_ui(st);
    }
    char a[10]; a[0]='V'; a[1]='O'; a[2]='L'; a[3]='U'; a[4]='M'; a[5]='E'; a[6]='_'; a[7]='U'; a[8]='P'; a[9]=0; send_cmd(a, (const char *)0);
}

__attribute__((used, noinline, aligned(4)))
void on_vol_touch(void *e) {
    if (!e) return;
    uint32_t code = *(uint8_t *)((uint8_t *)e + 8) & 0x7Fu;
    if (code != 1u && code != 2u && code != 8u) return;
    mp_state_t *st = GET_ST();
    if (!st) return;
    const void *indev = *(const void * volatile *)0x200C02E8u;
    if (!indev) return;
    struct { int16_t x; int16_t y; } pt;
    pt.x = 0; pt.y = 0;
    FN_LV_INDEV_GET_PT(indev, &pt);
    int32_t cap_h = st->show_hp ? 180 : 310;
    int32_t cap_abs_y = 58 + (st->show_hp ? 32 : 54);
    int32_t pct = ((cap_abs_y + cap_h - (int32_t)pt.y) * 100) / cap_h;
    if (pct < 0) pct = 0;
    if (pct > 100) pct = 100;
    int32_t vidx = (pct * 15 + 50) / 100;
    if (vidx < 0) vidx = 0;
    if (vidx > 15) vidx = 15;
    pct = (vidx * 100 + 7) / 15;
    st->volume_pct = pct;
    refresh_ui(st);
    if (code == 8u) {
        char a[12]; a[0]='V'; a[1]='O'; a[2]='L'; a[3]='U'; a[4]='M'; a[5]='E'; a[6]='_'; a[7]='S'; a[8]='E'; a[9]='T'; a[10]=0;
        char x[16]; x[0]='&'; x[1]='p'; x[2]='e'; x[3]='r'; x[4]='c'; x[5]='e'; x[6]='n'; x[7]='t'; x[8]='=';
        int32_t idx = 9;
        if (pct >= 100) { x[idx++]='1'; x[idx++]='0'; x[idx++]='0'; }
        else if (pct >= 10) { x[idx++]=(char)('0' + pct / 10); x[idx++]=(char)('0' + pct % 10); }
        else { x[idx++]=(char)('0' + pct); }
        x[idx] = 0;
        send_cmd(a, x);
    }
}

__attribute__((used, noinline, aligned(4)))
void on_prog_touch(void *e) {
    if (!e) return;
    uint32_t code = *(uint8_t *)((uint8_t *)e + 8) & 0x7Fu;
    if (code != 1u && code != 2u && code != 8u) return;
    mp_state_t *st = GET_ST();
    if (!st || st->dur_ms == 0) return;
    const void *indev = *(const void * volatile *)0x200C02E8u;
    if (!indev) return;
    struct { int16_t x; int16_t y; } pt;
    pt.x = 0; pt.y = 0;
    FN_LV_INDEV_GET_PT(indev, &pt);
    int32_t rel_x = (int32_t)pt.x - 14;
    if (rel_x < 0) rel_x = 0;
    if (rel_x > 308) rel_x = 308;
    uint32_t new_pos = (st->dur_ms / 308u) * (uint32_t)rel_x + ((st->dur_ms % 308u) * (uint32_t)rel_x) / 308u;
    st->pos_ms = new_pos;
    refresh_ui(st);
    if (code == 8u) {
        char a[6]; a[0]='S'; a[1]='E'; a[2]='E'; a[3]='K'; a[4]=0;
        char x[28];
        x[0]='&'; x[1]='p'; x[2]='o'; x[3]='s'; x[4]='i'; x[5]='t'; x[6]='i'; x[7]='o'; x[8]='n'; x[9]='M'; x[10]='s'; x[11]='=';
        char tmp[12];
        int32_t n = 0;
        uint32_t v = new_pos;
        if (v == 0) { tmp[n++] = '0'; }
        else { while (v > 0 && n < 11) { tmp[n++] = (char)('0' + (v % 10u)); v /= 10u; } }
        int32_t idx = 12;
        while (n > 0) x[idx++] = tmp[--n];
        x[idx] = 0;
        send_cmd(a, x);
    }
}

__attribute__((used, noinline, aligned(4)))
void on_btn_lang_ru(void *e) {
    (void)e;
    vibrate_click();
    mp_state_t *st = GET_ST();
    if (st) {
        st->is_ru = 1;
        refresh_ui(st);
        if (st->widget_card) render_widget_content(st, st->widget_card);
    }
    char a[10]; a[0]='S'; a[1]='E'; a[2]='T'; a[3]='_'; a[4]='L'; a[5]='A'; a[6]='N'; a[7]='G'; a[8]=0;
    char x[10]; x[0]='&'; x[1]='l'; x[2]='a'; x[3]='n'; x[4]='g'; x[5]='='; x[6]='r'; x[7]='u'; x[8]=0;
    send_cmd(a, x);
}

__attribute__((used, noinline, aligned(4)))
void on_btn_lang_en(void *e) {
    (void)e;
    vibrate_click();
    mp_state_t *st = GET_ST();
    if (st) {
        st->is_ru = 0;
        refresh_ui(st);
        if (st->widget_card) render_widget_content(st, st->widget_card);
    }
    char a[10]; a[0]='S'; a[1]='E'; a[2]='T'; a[3]='_'; a[4]='L'; a[5]='A'; a[6]='N'; a[7]='G'; a[8]=0;
    char x[10]; x[0]='&'; x[1]='l'; x[2]='a'; x[3]='n'; x[4]='g'; x[5]='='; x[6]='e'; x[7]='n'; x[8]=0;
    send_cmd(a, x);
}

__attribute__((used, noinline, aligned(4)))
void on_slide_up(void *e) {
    (void)e;
    mp_state_t *st = GET_ST();
    if (!st) return;
    if (st->cur_slide == 3u) st->cur_slide = st->show_hp ? 2u : 1u;
    else if (st->cur_slide > 0u) st->cur_slide--;
    refresh_ui(st);
}

__attribute__((used, noinline, aligned(4)))
void on_slide_down(void *e) {
    (void)e;
    mp_state_t *st = GET_ST();
    if (!st) return;
    if (st->cur_slide == 1u) st->cur_slide = st->show_hp ? 2u : 3u;
    else if (st->cur_slide < 3u) st->cur_slide++;
    refresh_ui(st);
}

__attribute__((used, noinline, aligned(4)))
void on_btn_qr_open(void *e) {
    (void)e;
    vibrate_click();
    mp_state_t *st = GET_ST();
    if (st && st->qr_modal) {
        st->qr_onboarding_done = 1;
        st->qr_auto_opened = 0;
        FN_LV_CLEAR_FLAG(st->qr_modal, LV_FLAG_HIDDEN);
        FN_LV_SET_POS(st->qr_modal, 0, 0);
        FN_LV_SET_SIZE(st->qr_modal, 336, 480);
    }
}

__attribute__((used, noinline, aligned(4)))
void on_btn_qr_close(void *e) {
    (void)e;
    vibrate_click();
    mp_state_t *st = GET_ST();
    if (st && st->qr_modal) {
        st->qr_onboarding_done = 1;
        st->qr_auto_opened = 0;
        FN_LV_ADD_FLAG(st->qr_modal, LV_FLAG_HIDDEN);
    }
}

/* ---------- Main Page UI (1:1 with index.ux + LVX_PAGE_TITLE + 220x220 cover) ---------- */

__attribute__((used, noinline, aligned(4)))
void on_main_create(void *page, void *root) {
    (void)page;
    mp_state_t *st = GET_ST();
    if (!root || !st) return;
    st->last_l_bat = -2;
    st->last_r_bat = -2;
    st->last_c_bat = -2;
    st->last_hp_conn = 255u;
    st->cover_dirty = 1;
    st->net_fail_cnt = 0;
    st->tick_cnt = 0;
    st->last_title[0] = (char)0xFF;
    st->last_title[1] = 0;
    st->last_art[0] = (char)0xFF;
    st->last_art[1] = 0;
    if (!st->qr_onboarding_done && !st->phone_connected) {
        st->qr_wait_ticks = 35u;
    }
    uint32_t base = GET_BASE();
    ensure_fonts(st);
    st->main_root = root;
    lv_zero_pad(root);
    LV_SET_BG_COLOR(root, 0x000000u);
    LV_SET_BG_OPA(root, 255u);
    LV_SET_BORDER_W(root, 0u);
    FN_LV_CLEAR_FLAG(root, LV_FLAG_SCROLL);

    /* Top system header "Music+" (58px, never clipped by scroller) */
    char hdr_t[8]; hdr_t[0]='M'; hdr_t[1]='u'; hdr_t[2]='s'; hdr_t[3]='i'; hdr_t[4]='c'; hdr_t[5]='+'; hdr_t[6]=0;
    FN_LVX_PAGE_TITLE(root, hdr_t, 0u, (void *)0, (void *)0);

    /* Vertical snap-scroll stage (336x422 at y=58) */
    st->scroller = FN_LV_OBJ_CREATE(root);
    if (!st->scroller) return;
    FN_LV_SET_SIZE(st->scroller, 336, SLIDE_H);
    FN_LV_SET_POS(st->scroller, 0, 58);
    lv_zero_pad(st->scroller);
    LV_SET_BG_OPA(st->scroller, 0u);
    LV_SET_BORDER_W(st->scroller, 0u);
    LV_SET_RADIUS(st->scroller, 0u);
    FN_LV_ADD_FLAG(st->scroller, LV_FLAG_SCROLL | LV_FLAG_SCROLL_ONE);
    FN_LV_CLEAR_FLAG(st->scroller, LV_FLAG_ELASTIC | LV_FLAG_MOMENTUM);
    FN_LV_SCROLL_SNAP_Y(st->scroller, 1u);
    FN_LV_SCROLLBAR_MODE(st->scroller, 0u);

    /* Slide 0: Player (y = 0, 336x422) */
    st->slide0 = make_box(st->scroller, 336, SLIDE_H, 0, 0, 0x000000u, 255u, 0u);
    if (st->slide0) {
        FN_LV_ADD_FLAG(st->slide0, LV_FLAG_SNAPPABLE);
        void *cov_box = make_box(st->slide0, 180, 180, 78, 2, 0x1A1A1Cu, 255u, 26u);
        if (cov_box) {
            LV_SET_CLIP_CORNER(cov_box, 1u);
            st->p0_img = FN_LV_IMG_CREATE(cov_box);
            if (st->p0_img) FN_LV_ALIGN(st->p0_img, 9, 0, 0);
        }
        char empty[2]; empty[0] = 0;
        st->p0_title = make_box(st->slide0, 316, 36, 10, 184, 0x000000u, 0u, 0u);
        if (st->p0_title) {
            st->p0_title_a = make_lbl(st->p0_title, hdr_t, 9, 0, 0, 0xFFFFFFu, st->p0_f_title);
            st->p0_title_b = make_lbl(st->p0_title, hdr_t, 7, 0, 0, 0xFFFFFFu, st->p0_f_title);
            if (st->p0_title_b) FN_LV_ADD_FLAG(st->p0_title_b, LV_FLAG_HIDDEN);
        }
        st->p0_artist = make_box(st->slide0, 310, 28, 13, 218, 0x000000u, 0u, 0u);
        if (st->p0_artist) {
            st->p0_art_a = make_lbl(st->p0_artist, empty, 9, 0, 0, 0xC8C8CEu, st->p0_f_artist);
            st->p0_art_b = make_lbl(st->p0_artist, empty, 7, 0, 0, 0xC8C8CEu, st->p0_f_artist);
            if (st->p0_art_b) FN_LV_ADD_FLAG(st->p0_art_b, LV_FLAG_HIDDEN);
        }

        void *pbg = make_box(st->slide0, 308, 10, 14, 244, 0x262628u, 255u, 5u);
        if (pbg) {
            st->p0_prog_fill = make_box(pbg, 10, 10, 0, 0, 0xFFFFFFu, 255u, 5u);
        }
        void *p_hit = make_box(st->slide0, 308, 26, 14, 236, 0x000000u, 0u, 0u);
        if (p_hit) {
            FN_LV_CLEAR_FLAG(p_hit, LV_FLAG_CHAIN_VER);
            FN_LV_ADD_EV(p_hit, (void (*)(void *))FN_PTR(base, on_prog_touch), 0u, (void *)0);
        }
        char z[6]; z[0]='0'; z[1]=':'; z[2]='0'; z[3]='0'; z[4]=0;
        st->p0_tcur = make_lbl(st->slide0, z, 1,  14, 256, 0xB8B8BEu, st->p0_f_time);
        st->p0_tdur = make_lbl(st->slide0, z, 3, -14, 256, 0xB8B8BEu, st->p0_f_time);

        /* Controls matching index.ux */
        st->p0_dis_btn = make_icon_btn(st->slide0, st, ICON_DISLIKE, 72, 72, 6,   274, 36u, 0x242426u, FN_PTR(base, on_btn_dislike), &st->p0_dis_img);
        make_icon_btn(st->slide0, st, ICON_PLAY,    108, 76, 114, 268, 38u, 0x242426u, FN_PTR(base, on_btn_play), &st->p0_play_img);
        st->p0_like_btn = make_icon_btn(st->slide0, st, ICON_LIKE,   72, 72, 258, 274, 36u, 0x242426u, FN_PTR(base, on_btn_like), &st->p0_like_img);
        make_icon_btn(st->slide0, st, ICON_PREV,    94,  62, 50,  338, 31u, 0x242426u, FN_PTR(base, on_btn_prev), (void **)0);
        make_icon_btn(st->slide0, st, ICON_NEXT,    94,  62, 192, 338, 31u, 0x242426u, FN_PTR(base, on_btn_next), (void **)0);

        void *dn0 = make_box(st->slide0, 336, 20, 0, 402, 0x000000u, 0u, 0u);
        if (dn0) {
            void *im = FN_LV_IMG_CREATE(dn0);
            if (im) { FN_LV_IMG_SET_SRC(im, get_icon(st, ICON_CHEVRON_DOWN)); FN_LV_ALIGN(im, 9, 0, 0); }
        }
    }

    /* Slide 1: Volume & Earbuds ANC */
    st->slide1 = make_box(st->scroller, 336, SLIDE_H, 0, SLIDE_H, 0x000000u, 255u, 0u);
    if (st->slide1) {
        FN_LV_ADD_FLAG(st->slide1, LV_FLAG_SNAPPABLE);
        void *up1 = make_box(st->slide1, 336, 16, 0, 0, 0x000000u, 0u, 0u);
        if (up1) {
            void *im = FN_LV_IMG_CREATE(up1);
            if (im) { FN_LV_IMG_SET_SRC(im, get_icon(st, ICON_CHEVRON_UP)); FN_LV_ALIGN(im, 9, 0, 0); }
        }
        st->p1_vol_minus = make_icon_btn(st->slide1, st, ICON_VOL_MINUS, 68, 68, 20,  112, 34u, 0x242426u, FN_PTR(base, on_btn_voldown), (void **)0);
        st->p1_vol_plus  = make_icon_btn(st->slide1, st, ICON_VOL_PLUS,  68, 68, 248, 112, 34u, 0x242426u, FN_PTR(base, on_btn_volup),   (void **)0);

        st->p1_vol_cap = make_box(st->slide1, 116, 180, 110, 14, 0x242426u, 255u, 30u);
        if (st->p1_vol_cap) {
            LV_SET_CLIP_CORNER(st->p1_vol_cap, 1u);
            FN_LV_CLEAR_FLAG(st->p1_vol_cap, LV_FLAG_CHAIN_VER);
            FN_LV_ADD_EV(st->p1_vol_cap, (void (*)(void *))FN_PTR(base, on_vol_touch), 0u, (void *)0);
            st->p1_vol_fill = make_box(st->p1_vol_cap, 116, 90, 0, 90, 0xF2F2F7u, 255u, 0u);
            char p50[4]; p50[0]='5'; p50[1]='0'; p50[2]='%'; p50[3]=0;
            st->p1_vol_lbl = make_lbl(st->p1_vol_cap, p50, 9, 0, -62, 0xA0A0A6u, st->f22);
            st->p1_vol_spk = FN_LV_IMG_CREATE(st->p1_vol_cap);
            if (st->p1_vol_spk) {
                FN_LV_IMG_SET_SRC(st->p1_vol_spk, get_icon(st, ICON_SPEAKER_DARK));
                FN_LV_ALIGN(st->p1_vol_spk, 9, 0, 56);
            }
        }

        st->p1_hp_sec = make_box(st->slide1, 336, 172, 0, 208, 0x000000u, 0u, 0u);
        if (st->p1_hp_sec) {
            char empty2[2]; empty2[0] = 0;
            st->p1_hp_title = make_lbl(st->p1_hp_sec, empty2, 9, 0, -67, 0xFFFFFFu, st->f17);
            void *cbs[3]; cbs[0] = FN_PTR(base, on_w_anc_transp); cbs[1] = FN_PTR(base, on_w_anc_on); cbs[2] = FN_PTR(base, on_w_anc_off);
            uint32_t ics[3]; ics[0] = ICON_ANC_TRANSP; ics[1] = ICON_ANC_ON; ics[2] = ICON_ANC_OFF;
            for (int i = 0; i < 3; i++) {
                int32_t sx = (i == 0) ? 12 : (i == 1 ? 118 : 224);
                void *slot = make_box(st->p1_hp_sec, 100, 122, sx, 34, 0x000000u, 0u, 0u);
                if (slot) {
                    FN_LV_ADD_EV(slot, (void (*)(void *))cbs[i], 7u, (void *)0);
                    void *im = FN_LV_IMG_CREATE(slot);
                    if (im) {
                        FN_LV_IMG_SET_SRC(im, get_icon(st, ics[i]));
                        FN_LV_ALIGN(im, 9, 0, -14);
                        st->p1_anc_imgs[i] = im;
                    }
                    char tmp[10];
                    if (i == 0) { tmp[0]='T'; tmp[1]='r'; tmp[2]='a'; tmp[3]='n'; tmp[4]='s'; tmp[5]='p'; tmp[6]='.'; tmp[7]=0; }
                    else if (i == 1) { tmp[0]='A'; tmp[1]='N'; tmp[2]='C'; tmp[3]=0; }
                    else { tmp[0]='O'; tmp[1]='f'; tmp[2]='f'; tmp[3]=0; }
                    st->p1_anc_lbls[i] = make_lbl(slot, tmp, 9, 0, 42, 0x8E8E93u, st->f14);
                    if (st->p1_anc_lbls[i]) {
                        FN_LV_SET_WIDTH(st->p1_anc_lbls[i], 98);
                        LV_SET_TEXT_ALIGN(st->p1_anc_lbls[i], 2u);
                        FN_LV_LBL_LONG(st->p1_anc_lbls[i], 4u);
                    }
                }
            }
        }

        void *dn1 = make_box(st->slide1, 336, 20, 0, 402, 0x000000u, 0u, 0u);
        if (dn1) {
            void *im = FN_LV_IMG_CREATE(dn1);
            if (im) { FN_LV_IMG_SET_SRC(im, get_icon(st, ICON_CHEVRON_DOWN)); FN_LV_ALIGN(im, 9, 0, 0); }
        }
    }

    /* Slide 2: Earbuds Battery */
    st->slide2 = make_box(st->scroller, 336, SLIDE_H, 0, SLIDE_H * 2, 0x000000u, 255u, 0u);
    if (st->slide2) {
        FN_LV_ADD_FLAG(st->slide2, LV_FLAG_SNAPPABLE);
        void *up2 = make_box(st->slide2, 336, 16, 0, 0, 0x000000u, 0u, 0u);
        if (up2) {
            void *im = FN_LV_IMG_CREATE(up2);
            if (im) { FN_LV_IMG_SET_SRC(im, get_icon(st, ICON_CHEVRON_UP)); FN_LV_ALIGN(im, 9, 0, 0); }
        }
        char dash[3]; dash[0]='-'; dash[1]='-'; dash[2]=0;
        st->p2_l_card = make_box(st->slide2, 156, 180, 8, 18, 0x242426u, 255u, 28u);
        if (st->p2_l_card) {
            char sL[2]; sL[0]='L'; sL[1]=0;
            st->p2_l_pct = make_lbl(st->p2_l_card, dash, 9, 0, -68, 0xFFFFFFu, st->f20);
            st->p2_l_ring = FN_LV_IMG_CREATE(st->p2_l_card);
            if (st->p2_l_ring) FN_LV_ALIGN(st->p2_l_ring, 9, 0, 16);
            st->p2_l_lbl = make_lbl(st->p2_l_card, sL, 9, 0, 16, 0xFFFFFFu, st->f28);
            st->p2_l_bat = FN_LV_IMG_CREATE(st->p2_l_card);
            if (st->p2_l_bat) FN_LV_ALIGN(st->p2_l_bat, 9, 0, 62);
        }
        st->p2_r_card = make_box(st->slide2, 156, 180, 8, 208, 0x242426u, 255u, 28u);
        if (st->p2_r_card) {
            char sR[2]; sR[0]='R'; sR[1]=0;
            st->p2_r_ring = FN_LV_IMG_CREATE(st->p2_r_card);
            if (st->p2_r_ring) FN_LV_ALIGN(st->p2_r_ring, 9, 0, -16);
            st->p2_r_lbl = make_lbl(st->p2_r_card, sR, 9, 0, -16, 0xFFFFFFu, st->f28);
            st->p2_r_bat = FN_LV_IMG_CREATE(st->p2_r_card);
            if (st->p2_r_bat) FN_LV_ALIGN(st->p2_r_bat, 9, 0, 30);
            st->p2_r_pct = make_lbl(st->p2_r_card, dash, 9, 0, 68, 0xFFFFFFu, st->f20);
        }
        st->p2_c_card = make_box(st->slide2, 156, 180, 172, 113, 0x242426u, 255u, 28u);
        if (st->p2_c_card) {
            char sC[5]; sC[0]='C'; sC[1]='a'; sC[2]='s'; sC[3]='e'; sC[4]=0;
            st->p2_c_ring = FN_LV_IMG_CREATE(st->p2_c_card);
            if (st->p2_c_ring) FN_LV_ALIGN(st->p2_c_ring, 9, 0, -16);
            st->p2_c_lbl = make_lbl(st->p2_c_card, sC, 9, 0, -16, 0xFFFFFFu, st->f24);
            st->p2_c_bat = FN_LV_IMG_CREATE(st->p2_c_card);
            if (st->p2_c_bat) FN_LV_ALIGN(st->p2_c_bat, 9, 0, 30);
            st->p2_c_pct = make_lbl(st->p2_c_card, dash, 9, 0, 68, 0xFFFFFFu, st->f20);
        }
        void *dn2 = make_box(st->slide2, 336, 20, 0, 402, 0x000000u, 0u, 0u);
        if (dn2) {
            void *im = FN_LV_IMG_CREATE(dn2);
            if (im) { FN_LV_IMG_SET_SRC(im, get_icon(st, ICON_CHEVRON_DOWN)); FN_LV_ALIGN(im, 9, 0, 0); }
        }
    }

    /* Slide 3: Settings (Language top, Connection centered, Credits bottom) */
    st->slide3 = make_box(st->scroller, 336, SLIDE_H, 0, SLIDE_H * 2, 0x000000u, 255u, 0u);
    if (st->slide3) {
        FN_LV_ADD_FLAG(st->slide3, LV_FLAG_SNAPPABLE);
        void *up3 = make_box(st->slide3, 336, 16, 0, 0, 0x000000u, 0u, 0u);
        if (up3) {
            void *im = FN_LV_IMG_CREATE(up3);
            if (im) { FN_LV_IMG_SET_SRC(im, get_icon(st, ICON_CHEVRON_UP)); FN_LV_ALIGN(im, 9, 0, 0); }
        }
        char s_ru[16];
        s_ru[0]=(char)0xD0; s_ru[1]=(char)0xA0; s_ru[2]=(char)0xD1; s_ru[3]=(char)0x83;
        s_ru[4]=(char)0xD1; s_ru[5]=(char)0x81; s_ru[6]=(char)0xD1; s_ru[7]=(char)0x81;
        s_ru[8]=(char)0xD0; s_ru[9]=(char)0xBA; s_ru[10]=(char)0xD0; s_ru[11]=(char)0xB8;
        s_ru[12]=(char)0xD0; s_ru[13]=(char)0xB9; s_ru[14]=0;
        char s_en[8]; s_en[0]='E'; s_en[1]='n'; s_en[2]='g'; s_en[3]='l'; s_en[4]='i'; s_en[5]='s'; s_en[6]='h'; s_en[7]=0;

        void *bru = make_box(st->slide3, 320, 84, 8, 20, 0x242426u, 255u, 28u);
        if (bru) {
            FN_LV_ADD_EV(bru, (void (*)(void *))FN_PTR(base, on_btn_lang_ru), 7u, (void *)0);
            make_lbl(bru, s_ru, 7, 24, 0, 0xFFFFFFu, st->f22);
            st->p3_ru_dot = make_box(bru, 40, 40, 256, 22, 0x5A5A60u, 255u, 20u);
            if (st->p3_ru_dot) {
                st->p3_ru_in = make_box(st->p3_ru_dot, 18, 18, 11, 11, 0xFFFFFFu, 0u, 9u);
            }
        }
        void *ben = make_box(st->slide3, 320, 84, 8, 114, 0x242426u, 255u, 28u);
        if (ben) {
            FN_LV_ADD_EV(ben, (void (*)(void *))FN_PTR(base, on_btn_lang_en), 7u, (void *)0);
            make_lbl(ben, s_en, 7, 24, 0, 0xFFFFFFu, st->f22);
            st->p3_en_dot = make_box(ben, 40, 40, 256, 22, 0x0A84FFu, 255u, 20u);
            if (st->p3_en_dot) {
                st->p3_en_in = make_box(st->p3_en_dot, 18, 18, 11, 11, 0xFFFFFFu, 255u, 9u);
            }
        }

        st->p3_conn_card = make_box(st->slide3, 320, 56, 8, 236, 0x381216u, 255u, 22u);
        if (st->p3_conn_card) {
            LV_SET_BORDER_W(st->p3_conn_card, 1u);
            LV_SET_BORDER_COLOR(st->p3_conn_card, 0x7D252Du);
            char nc[16]; nc[0]='N'; nc[1]='o'; nc[2]=' '; nc[3]='c'; nc[4]='o'; nc[5]='n'; nc[6]='n'; nc[7]='e'; nc[8]='c'; nc[9]='t'; nc[10]='i'; nc[11]='o'; nc[12]='n'; nc[13]=0;
            st->p3_conn_lbl = make_lbl(st->p3_conn_card, nc, 9, 0, 0, 0xFFFFFFu, st->f17);
        }

        void *cred = make_box(st->slide3, 320, 82, 8, 332, 0x242426u, 255u, 28u);
        if (cred) {
            char cr[20]; cr[0]='C'; cr[1]='r'; cr[2]='e'; cr[3]='a'; cr[4]='t'; cr[5]='e'; cr[6]='d'; cr[7]=' '; cr[8]='b'; cr[9]='y'; cr[10]=' '; cr[11]='v'; cr[12]='i'; cr[13]='s'; cr[14]='E'; cr[15]='X'; cr[16]='E'; cr[17]=0;
            st->p3_cred_lbl = make_lbl(cred, cr, 7, 20, 0, 0xFFFFFFu, st->f17);
            if (st->p3_cred_lbl) {
                FN_LV_SET_WIDTH(st->p3_cred_lbl, 212);
                FN_LV_LBL_LONG(st->p3_cred_lbl, 4u);
            }
            void *qrb = make_box(cred, 62, 42, 242, 20, 0x0A84FFu, 255u, 21u);
            if (qrb) {
                FN_LV_ADD_EV(qrb, (void (*)(void *))FN_PTR(base, on_btn_qr_open), 7u, (void *)0);
                char qrt[4]; qrt[0]='Q'; qrt[1]='R'; qrt[2]=0;
                make_lbl(qrb, qrt, 9, 0, 0, 0xFFFFFFu, st->f17);
            }
        }
    }

    /* QR Modal Overlay with real QR image (hidden until QR pressed) */
    st->qr_modal = make_box(root, 336, 480, 0, 0, 0x000000u, 245u, 0u);
    if (st->qr_modal) {
        FN_LV_ADD_FLAG(st->qr_modal, LV_FLAG_HIDDEN);
        void *qbox = make_box(st->qr_modal, 204, 204, 66, 44, 0xFFFFFFu, 255u, 24u);
        if (qbox) {
            void *qimg = FN_LV_IMG_CREATE(qbox);
            if (qimg) {
                FN_LV_IMG_SET_SRC(qimg, get_icon(st, ICON_QR));
                FN_LV_ALIGN(qimg, 9, 0, 0);
            }
        }
        char url_t[48];
        url_t[0]='D'; url_t[1]='o'; url_t[2]='w'; url_t[3]='n'; url_t[4]='l'; url_t[5]='o'; url_t[6]='a'; url_t[7]='d'; url_t[8]=' ';
        url_t[9]='l'; url_t[10]='i'; url_t[11]='n'; url_t[12]='k'; url_t[13]=' '; url_t[14]='f'; url_t[15]='o'; url_t[16]='r'; url_t[17]=' ';
        url_t[18]='c'; url_t[19]='o'; url_t[20]='m'; url_t[21]='p'; url_t[22]='a'; url_t[23]='n'; url_t[24]='i'; url_t[25]='o'; url_t[26]='n'; url_t[27]=' ';
        url_t[28]='a'; url_t[29]='n'; url_t[30]='d'; url_t[31]=' '; url_t[32]='w'; url_t[33]='a'; url_t[34]='t'; url_t[35]='c'; url_t[36]='h'; url_t[37]=' ';
        url_t[38]='a'; url_t[39]='p'; url_t[40]='p'; url_t[41]=0;
        st->p3_qr_hint = make_lbl(st->qr_modal, url_t, 2, 0, 262, 0xFFFFFFu, st->f20);
        if (st->p3_qr_hint) {
            FN_LV_SET_WIDTH(st->p3_qr_hint, 304);
            LV_SET_TEXT_ALIGN(st->p3_qr_hint, 2u);
            FN_LV_LBL_LONG(st->p3_qr_hint, 0u);
        }
        void *bb = make_box(st->qr_modal, 220, 52, 58, 398, 0x242426u, 255u, 26u);
        if (bb) {
            FN_LV_ADD_EV(bb, (void (*)(void *))FN_PTR(base, on_btn_qr_close), 7u, (void *)0);
            char bt[6]; bt[0]='B'; bt[1]='a'; bt[2]='c'; bt[3]='k'; bt[4]=0;
            st->p3_qr_back = make_lbl(bb, bt, 9, 0, 0, 0xFFFFFFu, st->f22);
        }
    }

    /* Toast Notification Overlay (hidden until triggered) */
    st->toast_box = make_box(root, 308, 56, 14, 396, 0x2C2C2Eu, 215u, 28u);
    if (st->toast_box) {
        LV_SET_BORDER_W(st->toast_box, 1u);
        LV_SET_BORDER_COLOR(st->toast_box, 0x48484Au);
        FN_LV_ADD_FLAG(st->toast_box, LV_FLAG_HIDDEN);
        char te[2]; te[0] = 0;
        st->toast_lbl = make_lbl(st->toast_box, te, 9, 0, 0, 0xFFFFFFu, st->f14);
        if (st->toast_lbl) {
            FN_LV_SET_WIDTH(st->toast_lbl, 288);
            LV_SET_TEXT_ALIGN(st->toast_lbl, 2u);
        }
    }

    refresh_ui(st);
}

__attribute__((used, noinline, aligned(4)))
void on_main_destroy(void *page) {
    (void)page;
    mp_state_t *st = GET_ST();
    if (st) {
        st->main_root = (void *)0;
        st->scroller = (void *)0;
        st->slide0 = (void *)0;
        st->slide1 = (void *)0;
        st->slide2 = (void *)0;
        st->slide3 = (void *)0;
        st->qr_modal = (void *)0;
        st->qr_auto_opened = 0u;
        st->toast_box = (void *)0;
        st->toast_lbl = (void *)0;
        st->toast_ticks = 0u;
        st->p0_img = (void *)0;
        st->p0_title = (void *)0;
        st->p0_title_a = (void *)0;
        st->p0_title_b = (void *)0;
        st->p0_artist = (void *)0;
        st->p0_art_a = (void *)0;
        st->p0_art_b = (void *)0;
        st->title_scroll_on = 0u;
        st->art_scroll_on = 0u;
        st->p2_l_ring = (void *)0;
        st->p2_r_ring = (void *)0;
        st->p2_c_ring = (void *)0;
    }
}

__attribute__((used, noinline, aligned(4)))
const char *get_app_title(void) {
    mp_state_t *st = GET_ST();
    char *s = st ? st->str_app_title : (char *)0x2015E240u;
    s[0]='M'; s[1]='u'; s[2]='s'; s[3]='i'; s[4]='c'; s[5]='+'; s[6]=0;
    return s;
}

__attribute__((used, noinline, aligned(4)))
int get_one(void) { return 1; }

/* ---------- Timers ---------- */

__attribute__((used, noinline, aligned(4)))
void net_uv_timer_cb(void *t) {
    (void)t;
    mp_state_t *st = GET_ST();
    if (!st || !st->uv_session) return;
    uint32_t base = GET_BASE();

    if (st->req_cmd_busy || st->req_state_busy || st->req_cover_busy) {
        st->req_busy_ticks++;
        if (st->req_busy_ticks > 100u) {
            st->req_cmd_busy = 0;
            st->req_state_busy = 0;
            st->req_cover_busy = 0;
            st->req_busy_ticks = 0;
            st->net_fail_cnt++;
            st->net_dbg_code = -9;
            if (st->net_fail_cnt >= 3u) st->phone_connected = 0;
            st->need_ui_refresh = 1;
            ((uv_req_init_fn)0x0C4F74A5u)(st->uv_loop, &st->uv_session);
        }
    } else {
        st->req_busy_ticks = 0;
    }

    if (st->has_pending_cmd && !st->req_cmd_busy && !st->req_state_busy && !st->req_cover_busy) {
        st->has_pending_cmd = 0u;
        st->cmd_dbg_stage = 2;
        int rc = start_http_get(&st->req_cmd_busy, st->pending_cmd, FN_PTR(base, on_http_cmd_done));
        if (rc == -1) { st->cmd_dbg_stage = 3; st->need_ui_refresh = 1; }
        else if (rc == -2) { st->cmd_dbg_stage = 4; st->need_ui_refresh = 1; }
        else if (rc == 0) { st->cmd_dbg_stage = 5; }
    }

    st->tick_cnt++;
    if (st->net_dbg_stage < 3) { st->net_dbg_stage = 3; st->need_ui_refresh = 1; }
    uint32_t poll_period = (st->main_root && (st->phone_connected || st->net_fail_cnt < 5u)) ? 20u : 60u;
    if ((st->main_root || st->widget_card) && (st->tick_cnt % poll_period) == 1u &&
        !st->req_state_busy && !st->req_cmd_busy && !st->req_cover_busy) {
        if (st->net_fail_cnt > 0u && (st->net_fail_cnt % 5u) == 0u) {
            ((uv_req_init_fn)0x0C4F74A5u)(st->uv_loop, &st->uv_session);
        }
        char q[20];
        q[0]='s'; q[1]='t'; q[2]='a'; q[3]='t'; q[4]='e'; q[5]='?'; q[6]='c'; q[7]='l';
        q[8]='i'; q[9]='e'; q[10]='n'; q[11]='t'; q[12]='='; q[13]='n'; q[14]='a'; q[15]='t';
        q[16]='i'; q[17]='v'; q[18]='e'; q[19]=0;
        start_http_get(&st->req_state_busy, q, FN_PTR(base, on_http_state_done));
    }

    if (st->need_cover_fetch && !st->req_cover_busy && !st->req_cmd_busy && !st->req_state_busy) {
        st->need_cover_fetch = 0;
        char q[44];
        q[0]='c'; q[1]='o'; q[2]='v'; q[3]='e'; q[4]='r'; q[5]='.'; q[6]='l'; q[7]='v';
        q[8]='i'; q[9]='m'; q[10]='g'; q[11]='?'; q[12]='c'; q[13]='l'; q[14]='i'; q[15]='e';
        q[16]='n'; q[17]='t'; q[18]='='; q[19]='n'; q[20]='a'; q[21]='t'; q[22]='i'; q[23]='v';
        q[24]='e'; q[25]='&'; q[26]='i'; q[27]='d'; q[28]='=';
        char tmp[12];
        int32_t n = 0;
        uint32_t v = st->cover_id;
        if (v == 0) tmp[n++] = '0';
        else { while (v > 0 && n < 11) { tmp[n++] = (char)('0' + (v % 10u)); v /= 10u; } }
        int32_t idx = 29;
        while (n > 0) q[idx++] = tmp[--n];
        q[idx] = 0;
        start_http_get(&st->req_cover_busy, q, FN_PTR(base, on_http_cover_done));
    }
}

__attribute__((used, noinline, aligned(4)))
void *net_thread_entry(void *arg) {
    mp_state_t *st = (mp_state_t *)arg;
    if (!st) return (void *)0;
    uint32_t base = GET_BASE();
    if (((uv_loop_init_fn)0x0C116195u)(st->uv_loop) == 0) {
        st->net_dbg_stage = 1; st->need_ui_refresh = 1;
        ((uv_req_init_fn)0x0C4F74A5u)(st->uv_loop, &st->uv_session);
        if (st->uv_session) {
            st->net_dbg_stage = 2; st->need_ui_refresh = 1;
            ((uv_timer_init_fn)0x0C111F31u)(st->uv_loop, st->net_uv_timer);
            ((uv_timer_start_fn)0x0C112069u)(st->net_uv_timer, (void (*)(void *))FN_PTR(base, net_uv_timer_cb), 200u, 50u);
            ((uv_run_fn)0x0C114FFDu)(st->uv_loop, 0);
        }
    }
    return (void *)0;
}

__attribute__((used, noinline, aligned(4)))
void on_net_timer(void *t) {
    (void)t;
    mp_state_t *st = GET_ST();
    if (!st) return;
    ensure_fonts(st);

    if (st->toast_ticks > 0u) {
        st->toast_ticks--;
        if (st->toast_ticks == 0u && st->main_root && st->toast_box) {
            FN_LV_ADD_FLAG(st->toast_box, LV_FLAG_HIDDEN);
        }
    }
    if (st->w_toast_ticks > 0u) {
        st->w_toast_ticks--;
        if (st->w_toast_ticks == 0u && st->widget_card && st->w_toast_box) {
            FN_LV_ADD_FLAG(st->w_toast_box, LV_FLAG_HIDDEN);
        }
    }

    if (st->main_root && st->qr_modal) {
        if (st->qr_auto_opened && st->phone_connected) {
            st->qr_auto_opened = 0;
            FN_LV_ADD_FLAG(st->qr_modal, LV_FLAG_HIDDEN);
        } else if (!st->qr_onboarding_done) {
            if (st->phone_connected) {
                st->qr_onboarding_done = 1;
            } else if (st->qr_wait_ticks > 0u) {
                st->qr_wait_ticks--;
                if (st->qr_wait_ticks == 0u) {
                    st->qr_onboarding_done = 1;
                    st->qr_auto_opened = 1;
                    FN_LV_CLEAR_FLAG(st->qr_modal, LV_FLAG_HIDDEN);
                    FN_LV_SET_POS(st->qr_modal, 0, 0);
                    FN_LV_SET_SIZE(st->qr_modal, 336, 480);
                }
            }
        }
    }

    if (st->need_ui_refresh) {
        st->need_ui_refresh = 0;
        refresh_ui(st);
    }

    if (st->need_widget_refresh && st->widget_card) {
        st->need_widget_refresh = 0;
        render_widget_content(st, st->widget_card);
    }

    if (st->main_root) {
        if (st->is_playing && st->phone_connected && st->dur_ms > 0u) {
            st->pos_ms += 50u;
            if (st->pos_ms > st->dur_ms) st->pos_ms = st->dur_ms;
            uint32_t sec = st->pos_ms / 1000u;
            if (sec != st->last_disp_sec) {
                st->last_disp_sec = sec;
                char tbuf[12];
                if (st->p0_tcur) { fmt_time(st->pos_ms, tbuf); FN_LV_LBL_TEXT(st->p0_tcur, tbuf); }
                if (st->p0_prog_fill) {
                    int32_t pw = (int32_t)((st->pos_ms * 308u) / st->dur_ms);
                    if (pw < 8) pw = 8;
                    if (pw > 308) pw = 308;
                    FN_LV_SET_SIZE(st->p0_prog_fill, pw, 10);
                }
            }
        }
        if (st->title_scroll_on && st->p0_title_a && st->p0_title_b) {
            if (st->title_pause > 0u) {
                st->title_pause--;
            } else {
                st->title_scroll_x -= 2;
                int32_t period = st->title_w + 72;
                if (st->title_scroll_x <= st->title_rest_x - period) {
                    st->title_scroll_x = st->title_rest_x;
                    st->title_pause = 30u;
                }
                FN_LV_ALIGN(st->p0_title_a, 7, st->title_scroll_x, 0);
                FN_LV_ALIGN(st->p0_title_b, 7, st->title_scroll_x + period, 0);
            }
        }
        if (st->art_scroll_on && st->p0_art_a && st->p0_art_b) {
            if (st->art_pause > 0u) {
                st->art_pause--;
            } else {
                st->art_scroll_x -= 2;
                int32_t period = st->art_w + 64;
                if (st->art_scroll_x <= st->art_rest_x - period) {
                    st->art_scroll_x = st->art_rest_x;
                    st->art_pause = 30u;
                }
                FN_LV_ALIGN(st->p0_art_a, 7, st->art_scroll_x, 0);
                FN_LV_ALIGN(st->p0_art_b, 7, st->art_scroll_x + period, 0);
            }
        }
    }
}

__attribute__((used, noinline, aligned(4)))
void on_widget_list_timer(void *t) {
    (void)t;
    void *root = *(void * volatile *)0x200CBC7Cu;
    if (!root) return;
    if (*(volatile uint32_t *)0x200A41C0u != 8u) return;

    uint8_t *node = *(uint8_t * volatile *)0x200A41C4u;
    while (node) {
        if (*(uint32_t *)node == APP_ID_MP) return;
        node = *(uint8_t **)(node + 12);
    }
    if (((lv_ll_get_len_fn)0x0C25AD9Bu)((void *)0x200A4098u) > 7u) return;

    uint32_t *n = ((lv_ll_ins_tail_fn)0x0C25ACB5u)((void *)0x200A41C0u);
    if (n) {
        n[0] = APP_ID_MP;
        n[1] = 1u;
        ((page_sel_redraw_fn)0x0C299885u)(root, 18u);
    }
}

__attribute__((used, noinline, aligned(4)))
void on_install_timer(void *t) {
    uint32_t base = GET_BASE();
    if (t) *(volatile int32_t *)((uint8_t *)t + 16) = 0;

    mp_state_t *st = (mp_state_t *)FN_MALLOC(sizeof(mp_state_t));
    if (!st) return;
    m_memset(st, 0, sizeof(mp_state_t));
    st->volume_pct = 50;
    st->left_bat = -1;
    st->right_bat = -1;
    st->case_bat = -1;
    st->last_l_bat = -2;
    st->last_r_bat = -2;
    st->last_c_bat = -2;
    st->last_hp_conn = 255u;
    st->show_hp = 0;
    st->hp_connected = 0;
    st->anc_mode = 0;
    st->can_like = 1;
    st->can_dislike = 1;
    init_icon_dsc(base, st->icon_dsc);
    SET_ST(st);

    st->str_pkg[0]='c'; st->str_pkg[1]='o'; st->str_pkg[2]='m'; st->str_pkg[3]='.';
    st->str_pkg[4]='f'; st->str_pkg[5]='a'; st->str_pkg[6]='l'; st->str_pkg[7]='i';
    st->str_pkg[8]='s'; st->str_pkg[9]='k'; st->str_pkg[10]='.'; st->str_pkg[11]='m';
    st->str_pkg[12]='p'; st->str_pkg[13]='n'; st->str_pkg[14]='a'; st->str_pkg[15]='t';
    st->str_pkg[16]='i'; st->str_pkg[17]='v'; st->str_pkg[18]='e'; st->str_pkg[19]=0;

    char *icon_path = init_ram_icon_fs(base);

    {
        uint8_t attr[16];
        m_memset(attr, 0, sizeof(attr));
        ((void (*)(void *))0x0C0E5191u)(attr);
        attr[0] = 100u;
        *(uint32_t *)(attr + 8) = 16384u;
        ((int (*)(uint32_t *, const void *, void *(*)(void *), void *))0x0C0E7489u)(&st->net_tid, attr, (void *(*)(void *))FN_PTR(base, net_thread_entry), st);
        ((void (*)(void *))0x0C0E51ADu)(attr);
    }

    uint8_t *p0 = (uint8_t *)FN_MALLOC(0x70u);
    uint8_t *ad = (uint8_t *)FN_MALLOC(0x3Cu);
    uint8_t *w0 = (uint8_t *)FN_MALLOC(0x40u);
    uint32_t *w_layouts = (uint32_t *)FN_MALLOC(4u);
    if (!p0 || !ad || !w0 || !w_layouts) return;

    m_memset(p0, 0, 0x70u);
    m_memset(ad, 0, 0x3Cu);
    m_memset(w0, 0, 0x40u);
    *w_layouts = 2u;

    *(uint32_t *)(p0 + 0x10) = 0x2C694D52u; /* "main" */
    *(uint32_t *)(p0 + 0x14) = (APP_ID_MP << 16);
    *(uint32_t *)(p0 + 0x18) = 0x00000090u;
    *(uint32_t *)(p0 + 0x24) = 0x00000704u;
    *(uint32_t *)(p0 + 0x48) = (uint32_t)(uintptr_t)FN_PTR(base, on_main_create);
    *(uint32_t *)(p0 + 0x60) = (uint32_t)(uintptr_t)FN_PTR(base, on_main_destroy);

    *(uint32_t *)(ad + 0x08) = (uint32_t)(uintptr_t)st->str_pkg;
    *(uint32_t *)(ad + 0x0C) = (uint32_t)(uintptr_t)icon_path;
    *(uint16_t *)(ad + 0x10) = (uint16_t)APP_ID_MP;
    *(uint32_t *)(ad + 0x1C) = (uint32_t)(uintptr_t)FN_PTR(base, get_app_title);
    *(uint32_t *)(ad + 0x28) = (uint32_t)(uintptr_t)FN_PTR(base, get_one);

    *(uint32_t *)(w0 + 0x00) = (APP_ID_MP << 16) | 0x0902u;
    *(uint32_t *)(w0 + 0x04) = (APP_ID_MP << 16);
    *(uint16_t *)(w0 + 0x0C) = 1u;
    *(uint32_t *)(w0 + 0x10) = (uint32_t)(uintptr_t)w_layouts;
    *(uint32_t *)(w0 + 0x18) = (uint32_t)(uintptr_t)FN_PTR(base, on_widget_update);
    *(uint32_t *)(w0 + 0x1C) = (uint32_t)(uintptr_t)FN_PTR(base, on_widget_noop);
    *(uint32_t *)(w0 + 0x20) = (uint32_t)(uintptr_t)FN_PTR(base, on_widget_noop);
    *(uint32_t *)(w0 + 0x28) = (uint32_t)(uintptr_t)FN_PTR(base, get_widget_name);
    *(uint32_t *)(w0 + 0x2C) = (uint32_t)(uintptr_t)FN_PTR(base, get_widget_preview);
    *(uint32_t *)(w0 + 0x38) = 0xFFu;

    const void *pages[1]; pages[0] = p0;
    int rc = ((app_install_fn)0x0C44B5D1u)(ad, pages, 1u);
    if (rc == 0) {
        uint32_t ev[3]; ev[0] = 24u; ev[1] = 0u; ev[2] = APP_ID_MP;
        ((app_launcher_ev_fn)0x0C2A7E49u)(ev);

        const void *w_arr[1]; w_arr[0] = w0;
        ((app_reg_widgets_fn)0x0C449CE1u)(ad, w_arr, 1u);

        volatile uint32_t *w_cnt = (volatile uint32_t *)0x200CBC68u;
        uint32_t * volatile *w_list = (uint32_t * volatile *)0x200CBC6Cu;
        uint32_t cnt = *w_cnt;
        if (cnt < 9u) {
            uint32_t *arr = (uint32_t *)FN_LV_MEM_ALLOC((cnt + 1u) * 8u);
            if (arr) {
                uint32_t *old = *w_list;
                for (uint32_t i = 0; i < cnt * 2u; i++) arr[i] = old ? old[i] : 0u;
                arr[cnt * 2u] = (APP_ID_MP << 16);
                arr[cnt * 2u + 1u] = 2u;
                *w_list = arr;
                *w_cnt = cnt + 1u;
            }
        }
        ((eventbus_post_fn)0x0C4379F5u)(0x00100005u, (void *)0, 0u);
        FN_LV_TIMER_CREATE((void (*)(void *))FN_PTR(base, on_widget_list_timer), 250u, (void *)0);
        FN_LV_TIMER_CREATE((void (*)(void *))FN_PTR(base, on_net_timer), 50u, (void *)0);

        /* Push notification on install */
        uint8_t nmsg[88];
        m_memset(nmsg, 0, sizeof(nmsg));
        char t_tit[24];
        t_tit[0]='T'; t_tit[1]='h'; t_tit[2]='e'; t_tit[3]=' ';
        t_tit[4]='a'; t_tit[5]='p'; t_tit[6]='p'; t_tit[7]=' ';
        t_tit[8]='i'; t_tit[9]='s'; t_tit[10]=' ';
        t_tit[11]='i'; t_tit[12]='n'; t_tit[13]='s'; t_tit[14]='t';
        t_tit[15]='a'; t_tit[16]='l'; t_tit[17]='l'; t_tit[18]='e';
        t_tit[19]='d'; t_tit[20]='!'; t_tit[21]=0;
        char t_msg[56];
        t_msg[0]='D'; t_msg[1]='o'; t_msg[2]='n'; t_msg[3]='\''; t_msg[4]='t'; t_msg[5]=' ';
        t_msg[6]='f'; t_msg[7]='o'; t_msg[8]='r'; t_msg[9]='g'; t_msg[10]='e'; t_msg[11]='t'; t_msg[12]=' ';
        t_msg[13]='t'; t_msg[14]='o'; t_msg[15]=' '; t_msg[16]='i'; t_msg[17]='n'; t_msg[18]='s'; t_msg[19]='t';
        t_msg[20]='a'; t_msg[21]='l'; t_msg[22]='l'; t_msg[23]=' '; t_msg[24]='t'; t_msg[25]='h'; t_msg[26]='e'; t_msg[27]=' ';
        t_msg[28]='c'; t_msg[29]='o'; t_msg[30]='m'; t_msg[31]='p'; t_msg[32]='a'; t_msg[33]='n'; t_msg[34]='i'; t_msg[35]='o'; t_msg[36]='n'; t_msg[37]=' ';
        t_msg[38]='a'; t_msg[39]='p'; t_msg[40]='p'; t_msg[41]=' '; t_msg[42]='o'; t_msg[43]='n'; t_msg[44]=' ';
        t_msg[45]='y'; t_msg[46]='o'; t_msg[47]='u'; t_msg[48]='r'; t_msg[49]=' '; t_msg[50]='p'; t_msg[51]='h';
        t_msg[52]='o'; t_msg[53]='n'; t_msg[54]='e'; t_msg[55]=0;

        char t_app[8]; t_app[0]='M'; t_app[1]='u'; t_app[2]='s'; t_app[3]='i'; t_app[4]='c'; t_app[5]='+'; t_app[6]=0;
        *(void **)(nmsg + 0x0C) = alloc_str(t_app);
        *(void **)(nmsg + 0x10) = alloc_str(t_tit);
        *(void **)(nmsg + 0x14) = alloc_str(t_msg);
        *(void **)(nmsg + 0x1C) = icon_path;
        *(void **)(nmsg + 0x20) = icon_path;
        uint32_t *d = (uint32_t *)FN_LV_MEM_ALLOC(12u);
        if (d) {
            d[0] = (uint32_t)(uintptr_t)(d + 1);
            d[1] = 0u;
            d[2] = (uint32_t)(uintptr_t)st->str_pkg;
            *(void **)(nmsg + 0x54) = d;
            nmsg[0x50] = 1u;
        }
        ((notify_post_fn)0x0C4F1C45u)(nmsg);
    }
}

__attribute__((section(".text.entry")))
int app_entry(uint32_t base) {
    *(volatile uint32_t *)0x2015E220u = base;
    FN_LV_TIMER_CREATE((void (*)(void *))FN_PTR(base, on_install_timer), 50u, (void *)0);
    return 42;
}
#endif
