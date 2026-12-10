-- Minimal pure Lua 5.4 QR Code encoder (Byte mode, ECC-L, Versions 1..6)
local M = {}

local GF_EXP, GF_LOG = {}, {}
do
    local x = 1
    for i = 0, 254 do
        GF_EXP[i] = x
        GF_LOG[x] = i
        x = x << 1
        if (x & 0x100) ~= 0 then x = x ~ 0x11d end
    end
    for i = 255, 511 do GF_EXP[i] = GF_EXP[i - 255] end
end

local function gf_mul(a, b)
    if a == 0 or b == 0 then return 0 end
    return GF_EXP[GF_LOG[a] + GF_LOG[b]]
end

local function rs_gen(deg)
    local poly = {1}
    for i = 0, deg - 1 do
        local next_p = {}
        for j = 1, #poly + 1 do next_p[j] = 0 end
        local root = GF_EXP[i]
        for j = 1, #poly do
            next_p[j] = next_p[j] ~ poly[j]
            next_p[j + 1] = next_p[j + 1] ~ gf_mul(poly[j], root)
        end
        poly = next_p
    end
    return poly
end

local function rs_encode(data, ec_len)
    local gen = rs_gen(ec_len)
    local res = {}
    for i = 1, #data do res[i] = data[i] end
    for i = 1, ec_len do res[#data + i] = 0 end
    for i = 1, #data do
        local coef = res[i]
        if coef ~= 0 then
            for j = 2, #gen do
                res[i + j - 1] = res[i + j - 1] ~ gf_mul(gen[j], coef)
            end
        end
    end
    local ec = {}
    for i = 1, ec_len do ec[i] = res[#data + i] end
    return ec
end

-- Version table: { data_cw, ec_cw_per_block, num_blocks, align_pos }
local VER = {
    { 19,  7, 1, {} },
    { 34, 10, 1, {6, 18} },
    { 55, 15, 1, {6, 22} },
    { 80, 20, 1, {6, 26} },
    { 108, 26, 1, {6, 30} },
    { 136, 18, 2, {6, 34} },
}

-- Format info strings for ECC-L (01), masks 0..7 (pre-computed BCH(15,5) ^ 0x5412)
local FMT_L = {
    [0] = 0x77c4, [1] = 0x72f3, [2] = 0x7daa, [3] = 0x789d,
    [4] = 0x662f, [5] = 0x6318, [6] = 0x6c41, [7] = 0x6976,
}

function M.encode(text)
    if #text > 134 then text = text:sub(1, 134) end
    local v = 1
    while v <= #VER do
        -- Byte mode overhead: 4 bits mode + 8 bits len + 4 bits terminator = 16 bits = 2 bytes
        if #text + 2 <= VER[v][1] then break end
        v = v + 1
    end
    if v > #VER then v = #VER end

    local spec = VER[v]
    local total_dcw, ec_len, blocks, align = spec[1], spec[2], spec[3], spec[4]
    local size = 17 + 4 * v

    -- Build bit stream
    local bits = {}
    local function push_bits(val, n)
        for i = n - 1, 0, -1 do
            bits[#bits + 1] = (val >> i) & 1
        end
    end
    push_bits(4, 4) -- Byte mode
    push_bits(#text, 8)
    for i = 1, #text do push_bits(text:byte(i), 8) end
    local max_bits = total_dcw * 8
    local term = math.min(4, max_bits - #bits)
    push_bits(0, term)
    while (#bits % 8) ~= 0 do bits[#bits + 1] = 0 end

    local cw = {}
    for i = 1, #bits, 8 do
        local b = 0
        for j = 0, 7 do b = (b << 1) | bits[i + j] end
        cw[#cw + 1] = b
    end
    local pad_bytes = {0xEC, 0x11}
    local pi = 1
    while #cw < total_dcw do
        cw[#cw + 1] = pad_bytes[pi]
        pi = 3 - pi
    end

    -- Split into blocks & compute EC
    local b_sz = total_dcw // blocks
    local data_blocks, ec_blocks = {}, {}
    local idx = 1
    for b = 1, blocks do
        local db = {}
        for i = 1, b_sz do db[i] = cw[idx]; idx = idx + 1 end
        data_blocks[b] = db
        ec_blocks[b] = rs_encode(db, ec_len)
    end

    local stream = {}
    for i = 1, b_sz do
        for b = 1, blocks do stream[#stream + 1] = data_blocks[b][i] end
    end
    for i = 1, ec_len do
        for b = 1, blocks do stream[#stream + 1] = ec_blocks[b][i] end
    end

    -- Matrix init: nil = unset, true/false = fixed, 0/1 = data
    local mat, fixed = {}, {}
    for r = 0, size - 1 do
        mat[r] = {}
        fixed[r] = {}
    end

    local function set_mod(r, c, val, is_fixed)
        if r >= 0 and r < size and c >= 0 and c < size then
            mat[r][c] = val and 1 or 0
            if is_fixed then fixed[r][c] = true end
        end
    end

    local function draw_finder(r0, c0)
        for dr = -1, 7 do
            for dc = -1, 7 do
                local r, c = r0 + dr, c0 + dc
                if r >= 0 and r < size and c >= 0 and c < size then
                    local on = (dr >= 0 and dr <= 6 and dc >= 0 and dc <= 6) and
                        (dr == 0 or dr == 6 or dc == 0 or dc == 6 or (dr >= 2 and dr <= 4 and dc >= 2 and dc <= 4))
                    set_mod(r, c, on, true)
                end
            end
        end
    end

    draw_finder(0, 0)
    draw_finder(0, size - 7)
    draw_finder(size - 7, 0)

    -- Alignment patterns
    for _, ar in ipairs(align) do
        for _, ac in ipairs(align) do
            if not fixed[ar][ac] then
                for dr = -2, 2 do
                    for dc = -2, 2 do
                        local on = (math.abs(dr) == 2 or math.abs(dc) == 2 or (dr == 0 and dc == 0))
                        set_mod(ar + dr, ac + dc, on, true)
                    end
                end
            end
        end
    end

    -- Timing patterns
    for i = 8, size - 9 do
        local on = (i % 2) == 0
        if not fixed[6][i] then set_mod(6, i, on, true) end
        if not fixed[i][6] then set_mod(i, 6, on, true) end
    end

    -- Dark module + reserve format info
    set_mod(size - 8, 8, true, true)
    for i = 0, 8 do
        if not fixed[8][i] then set_mod(8, i, false, true) end
        if not fixed[i][8] then set_mod(i, 8, false, true) end
    end
    for i = 0, 7 do
        if not fixed[8][size - 1 - i] then set_mod(8, size - 1 - i, false, true) end
        if not fixed[size - 1 - i][8] then set_mod(size - 1 - i, 8, false, true) end
    end

    -- Place data bits (mask 0: (r + c) % 2 == 0)
    local s_bits = {}
    for _, b in ipairs(stream) do
        for i = 7, 0, -1 do s_bits[#s_bits + 1] = (b >> i) & 1 end
    end
    local bi = 1
    local dir = -1
    local c = size - 1
    while c >= 1 do
        if c == 6 then c = c - 1 end
        local r = (dir == -1) and (size - 1) or 0
        while r >= 0 and r < size do
            for dc = 0, 1 do
                local cc = c - dc
                if not fixed[r][cc] then
                    local bit = (bi <= #s_bits) and s_bits[bi] or 0
                    bi = bi + 1
                    if ((r + cc) % 2) == 0 then bit = bit ~ 1 end
                    mat[r][cc] = bit
                end
            end
            r = r + dir
        end
        dir = -dir
        c = c - 2
    end

    -- Write format info for mask 0
    local fmt = FMT_L[0]
    for i = 0, 14 do
        local bit = ((fmt >> (14 - i)) & 1) == 1
        if i < 6 then set_mod(8, i, bit, true)
        elseif i < 8 then set_mod(8, i + 1, bit, true)
        elseif i == 8 then set_mod(7, 8, bit, true)
        else set_mod(14 - i, 8, bit, true) end

        if i < 7 then set_mod(size - 1 - i, 8, bit, true)
        else set_mod(8, size - 15 + i, bit, true) end
    end

    return mat, size
end

return M
