local key = KEYS[1]

local capacity = tonumber(ARGV[1])
local refill_rate = tonumber(ARGV[2])
local current_time = tonumber(ARGV[3])

local bucket = redis.call("HMGET", key, "tokens", "timestamp")

local tokens = tonumber(bucket[1])
local last_refill = tonumber(bucket[2])

-- Fix: check BOTH fields, treat any missing field as a fresh bucket
if tokens == nil or last_refill == nil then
    tokens = capacity
    last_refill = current_time
else
    -- Only refill if this is an existing bucket with valid timestamps
    local delta = current_time - last_refill
    if delta < 0 then delta = 0 end  -- guard against clock skew

    local refill = (delta / 1000) * refill_rate
    tokens = math.min(capacity, tokens + refill)
end

local allowed = 0

if tokens >= 1 then
    allowed = 1
    tokens = tokens - 1
end

redis.call("HMSET", key,
        "tokens", tokens,
        "timestamp", current_time
)

redis.call("EXPIRE", key, 120)

return allowed