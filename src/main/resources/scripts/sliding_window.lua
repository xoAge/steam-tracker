-- Скользящее окно на ZSET.
-- KEYS[1] - ключ окна, ARGV[1] - лимит, ARGV[2] - длина окна в мс, ARGV[3] - уникальный id запроса.
-- Ответ: {разрешено (1/0), сколько осталось, через сколько мс повторить}
local key = KEYS[1]
local limit = tonumber(ARGV[1])
local window = tonumber(ARGV[2])
local member = ARGV[3]

-- Время берём у Redis
local time = redis.call('TIME')
local now = tonumber(time[1]) * 1000 + math.floor(tonumber(time[2]) / 1000)

redis.call('ZREMRANGEBYSCORE', key, 0, now - window)
local count = redis.call('ZCARD', key)

if count < limit then
    redis.call('ZADD', key, now, member)
    redis.call('PEXPIRE', key, window)
    return {1, limit - count - 1, 0}
end

local oldest = redis.call('ZRANGE', key, 0, 0, 'WITHSCORES')
local retry = tonumber(oldest[2]) + window - now
return {0, 0, math.max(retry, 1)}
