import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import Grid from "@mui/material/Grid";
import Paper from "@mui/material/Paper";
import Container from "@mui/material/Container";
import PetsOutlinedIcon from "@mui/icons-material/PetsOutlined";
import FavoriteBorderOutlinedIcon from "@mui/icons-material/FavoriteBorderOutlined";
import GroupsOutlinedIcon from "@mui/icons-material/GroupsOutlined";
import VolunteerActivismOutlinedIcon from "@mui/icons-material/VolunteerActivismOutlined";

const VALUES = [
  {
    icon: <PetsOutlinedIcon />,
    title: "رفاه حیوانات",
    text: "ما باور داریم هر حیوان خانگی سزاوار زندگی سالم و شاد است؛ به همین دلیل آموزش و آگاهی‌رسانی را در اولویت قرار می‌دهیم.",
  },
  {
    icon: <FavoriteBorderOutlinedIcon />,
    title: "عشق و مراقبت",
    text: "در بنجی، دوستداران حیوانات دور هم جمع می‌شوند تا تجربه‌های خود را درباره نگهداری و مراقبت از حیوانات به اشتراک بگذارند.",
  },
  {
    icon: <GroupsOutlinedIcon />,
    title: "جامعه‌محوری",
    text: "ما به قدرت جامعه ایمان داریم؛ جایی که هر عضو می‌تواند در پیدا کردن حیوان گمشده‌ای کمک کند یا از تجربه دیگران بیاموزد.",
  },
  {
    icon: <VolunteerActivismOutlinedIcon />,
    title: "مسئولیت‌پذیری",
    text: "تشویق به پذیرش مسئولیت در برابر حیوانات و ترویج نگهداری آگاهانه از اهداف اصلی ماست.",
  },
];

export default function AboutPage() {
  return (
    <Container maxWidth="lg" sx={{ py: 4 }}>
      <Box sx={{ mb: 4, textAlign: "center" }}>
        <Typography variant="h4" component="h1" sx={{ fontWeight: 700, mb: 1 }}>
          درباره بنجی
        </Typography>
        <Typography variant="body1" color="text.secondary" sx={{ maxWidth: 720, mx: "auto" }}>
          بنجی پلتفرمی است که برای دوستداران حیوانات خانگی ساخته شده تا ارتباط،
          کمک‌رسانی و آگاهی را به یک تجربه ساده و دلپذیر تبدیل کند.
        </Typography>
      </Box>

      <Box sx={{ mb: 5 }}>
        <Typography variant="h5" component="h2" sx={{ fontWeight: 700, mb: 2 }}>
          داستان ما
        </Typography>
        <Typography variant="body1" component="p" color="text.secondary" sx={{ mb: 2 }}>
          بنجی از یک ایده ساده آغاز شد: «چطور می‌توانیم به حیوانات گمشده کمک کنیم
          سریع‌تر به خانه بازگردند؟» این سؤال ما را به سمت ساخت شبکه‌ای کشاند که در
          آن هر کس بتواند یک حیوان گمشده را گزارش کند، عکس آن را به اشتراک بگذارد و
          از اعضای جامعه بخواهد در پیدا کردنش کمک کنند.
        </Typography>
        <Typography variant="body1" component="p" color="text.secondary" sx={{ mb: 2 }}>
          با گذشت زمان، بنجی فراتر از یک سرویس پیدا کردن حیوانات رشد کرد. امروز ما
          خدمات مشاوره تخصصی برای مراقبت از حیوانات، پرونده‌ی سلامت دیجیتال و
          محتوای آموزشی را نیز ارائه می‌دهیم تا تجربه‌ی کامل‌تری برای صاحبان حیوانات
          فراهم کنیم.
        </Typography>
        <Typography variant="body1" component="p" color="text.secondary">
          ما باور داریم که هر حیوان شایسته عشق و احترام است و نقش هر یک از ما در این
          جامعه می‌تواند تفاوتی واقعی در زندگی یک حیوان ایجاد کند.
        </Typography>
      </Box>

      <Box sx={{ mb: 5 }}>
        <Typography variant="h5" component="h2" sx={{ fontWeight: 700, mb: 2 }}>
          چرا بنجی؟
        </Typography>
        <Typography variant="body1" component="p" color="text.secondary">
          بنجی تنها یک وب‌سایت نیست؛ یک جامعه‌ی فعال است. اعضای ما در پیدا کردن
          حیوانات گمشده، اشتراک‌گذاری دانش و حمایت از یکدیگر نقش کلیدی دارند.
          هدف ما ساختن فضایی امن و دوستانه برای همه‌ی کسانی است که به حیوانات اهمیت
          می‌دهند.
        </Typography>
      </Box>

      <Box sx={{ mb: 5 }}>
        <Typography variant="h5" component="h2" sx={{ fontWeight: 700, mb: 3 }}>
          ارزش‌های ما
        </Typography>
        <Grid container spacing={2}>
          {VALUES.map((value) => (
            <Grid key={value.title} size={{ xs: 12, sm: 6, md: 3 }}>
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
                <Box
                  sx={{
                    display: "inline-flex",
                    alignItems: "center",
                    justifyContent: "center",
                    width: 48,
                    height: 48,
                    borderRadius: "50%",
                    bgcolor: "primary.main",
                    color: "primary.contrastText",
                    mb: 1.5,
                  }}
                >
                  {value.icon}
                </Box>
                <Typography variant="h6" sx={{ fontWeight: 700, mb: 1 }}>
                  {value.title}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  {value.text}
                </Typography>
              </Paper>
            </Grid>
          ))}
        </Grid>
      </Box>

      <Box
        sx={{
          p: 3,
          borderRadius: 2,
          bgcolor: "primary.main",
          color: "primary.contrastText",
          textAlign: "center",
        }}
      >
        <Typography variant="h6" sx={{ fontWeight: 700, mb: 0.5 }}>
          به ما بپیوندید
        </Typography>
        <Typography variant="body2">
          اگر به حیوانات و بهبود زندگی آن‌ها اهمیت می‌دهید، بنجی جای شماست.
        </Typography>
      </Box>
    </Container>
  );
}