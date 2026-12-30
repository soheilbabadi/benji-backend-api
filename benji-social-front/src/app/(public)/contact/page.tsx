import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import Grid from "@mui/material/Grid";
import Paper from "@mui/material/Paper";
import Container from "@mui/material/Container";
import Link from "@mui/material/Link";
import EmailOutlinedIcon from "@mui/icons-material/EmailOutlined";
import PhoneOutlinedIcon from "@mui/icons-material/PhoneOutlined";
import ChatOutlinedIcon from "@mui/icons-material/ChatOutlined";
import SendOutlinedIcon from "@mui/icons-material/SendOutlined";
import PlaceOutlinedIcon from "@mui/icons-material/PlaceOutlined";
import AppLink from "@/components/Link";

/** Office location, from the Google Maps share link below. */
const OFFICE_LOCATION = {
  lat: 35.7212255,
  lng: 51.3386981,
  mapsUrl: "https://maps.app.goo.gl/s4HpL5aH2HfHzZxYA",
};

const MAP_EMBED_URL = `https://www.google.com/maps?q=${OFFICE_LOCATION.lat},${OFFICE_LOCATION.lng}&z=17&output=embed`;

const CONTACT_CHANNELS = [
  {
    icon: <EmailOutlinedIcon />,
    title: "ایمیل",
    value: "barzigan.co@gmail.com",
    href: "mailto:barzigan.co@gmail.com",
  },
  {
    icon: <PhoneOutlinedIcon />,
    title: "تلفن",
    value: "۰۹۰۳۱۳۷۸۱۰۳",
    href: "tel:+989031378103",
  },
  {
    icon: <ChatOutlinedIcon />,
    title: "واتس‌اپ",
    value: "۰۹۰۳۱۳۷۸۱۰۳",
    href: "https://wa.me/989031378103",
  },
  {
    icon: <SendOutlinedIcon />,
    title: "تلگرام",
    value: "@benji_support",
    href: "https://t.me/benji_support",
  },
];

export default function ContactPage() {
  return (
    <Container maxWidth="lg" sx={{ py: 4 }}>
      <Box sx={{ mb: 4, textAlign: "center" }}>
        <Typography variant="h4" component="h1" sx={{ fontWeight: 700, mb: 1 }}>
          تماس با ما
        </Typography>
        <Typography variant="body1" color="text.secondary" sx={{ maxWidth: 640, mx: "auto" }}>
          برای ارتباط با تیم بنجی، از یکی از راه‌های زیر استفاده کنید. ما در سریع‌ترین
          زمان ممکن پاسخگوی شما خواهیم بود.
        </Typography>
      </Box>

      <Grid container spacing={2} sx={{ mb: 4 }}>
        {CONTACT_CHANNELS.map((channel) => (
          <Grid key={channel.title} size={{ xs: 12, sm: 6, md: 3 }}>
            <Paper
              elevation={0}
              sx={{
                p: 3,
                height: "100%",
                textAlign: "center",
                border: "1px solid",
                borderColor: "divider",
                borderRadius: 2,
              }}
            >
              <Box
                sx={{
                  display: "inline-flex",
                  alignItems: "center",
                  justifyContent: "center",
                  width: 56,
                  height: 56,
                  borderRadius: "50%",
                  bgcolor: "primary.main",
                  color: "primary.contrastText",
                  mb: 1.5,
                }}
              >
                {channel.icon}
              </Box>
              <Typography variant="subtitle1" sx={{ fontWeight: 700 }}>
                {channel.title}
              </Typography>
              <Link
                component={AppLink}
                href={channel.href}
                underline="hover"
                color="text.secondary"
                sx={{
                  fontSize: "0.875rem",
                  wordBreak: "break-all",
                  unicodeBidi: "plaintext",
                }}
              >
                {channel.value}
              </Link>
            </Paper>
          </Grid>
        ))}
      </Grid>

      <Grid container spacing={3}>
        <Grid size={{ xs: 12, md: 5 }}>
          <Paper
            elevation={0}
            sx={{
              p: 3,
              height: "100%",
              border: "1px solid",
              borderColor: "divider",
              borderRadius: 2,
            }}
          >
            <Box sx={{ display: "flex", alignItems: "center", gap: 1, mb: 2 }}>
              <PlaceOutlinedIcon color="primary" />
              <Typography variant="h6" sx={{ fontWeight: 700 }}>
                آدرس ما
              </Typography>
            </Box>
            <Typography variant="body2" component="p" color="text.secondary" sx={{ mb: 2 }}>
              تهران، تهران، خیابان شهید رحیمی-کوچه سیار
            </Typography>
            <Typography variant="body2" component="p" color="text.secondary" sx={{ mb: 2 }}>
              کد پستی: ۱۴۵۱۷۸۴۱۵۱
            </Typography>
            <Typography variant="body2" component="p" color="text.secondary" sx={{ mb: 2 }}>
              ساعات کاری: شنبه تا پنجشنبه، ۹ صبح تا ۶ عصر
            </Typography>
            <Typography variant="body2" component="p" color="text.secondary" sx={{ mb: 2 }}>
              در صورت نیاز به پشتیبانی فوری، از طریق واتس‌اپ یا تلگرام با ما در
              ارتباط باشید.
            </Typography>
            <Link
              href={OFFICE_LOCATION.mapsUrl}
              target="_blank"
              rel="noopener noreferrer"
              underline="hover"
              sx={{ fontSize: "0.875rem", fontWeight: 600 }}
            >
              مسیریابی در گوگل مپ
            </Link>
          </Paper>
        </Grid>

        <Grid size={{ xs: 12, md: 7 }}>
          <Paper
            elevation={0}
            sx={{
              p: 0,
              overflow: "hidden",
              border: "1px solid",
              borderColor: "divider",
              borderRadius: 2,
              height: "100%",
              minHeight: 400,
            }}
          >
            <iframe
              title="موقعیت بنجی روی نقشه"
              src={MAP_EMBED_URL}
              width="100%"
              height="100%"
              style={{ border: 0, display: "block", minHeight: 400 }}
              loading="lazy"
              allowFullScreen
              referrerPolicy="no-referrer-when-downgrade"
            />
          </Paper>
        </Grid>
      </Grid>
    </Container>
  );
}