-- Демонстрационные данные: несколько известных игр, чтобы сбор работал сразу после запуска.
INSERT INTO tracked_app (app_id, name) VALUES
                                           (730, 'Counter-Strike 2'),
                                           (570, 'Dota 2'),
                                           (1245620, 'ELDEN RING'),
                                           (1091500, 'Cyberpunk 2077'),
                                           (271590, 'Grand Theft Auto V')
    ON CONFLICT (app_id) DO NOTHING;