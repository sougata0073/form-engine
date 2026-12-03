insert into users(id, google_id, user_name, email, is_email_verified, avatar_url, created_at)
values ('9427f317-8b2f-4990-ba25-ba1922983613', '103606905013469182116',
        'Sougata Saha', 'sahasougata459@gmail.com',
        TRUE, 'https://lh3.googleusercontent.com/a/ACg8ocI9rddtkg1D0SeeYLBAPQ8iK16U_CvgJWIUbTVB8FSVbeqqUJyD=s96-c',
        NOW()) ON CONFLICT (id) DO NOTHING;