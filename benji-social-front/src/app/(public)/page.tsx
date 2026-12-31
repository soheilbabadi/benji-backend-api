import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Container from "@mui/material/Container";
import Grid from "@mui/material/Grid";
import Paper from "@mui/material/Paper";
import Typography from "@mui/material/Typography";
import PetsOutlinedIcon from "@mui/icons-material/PetsOutlined";
import SearchOutlinedIcon from "@mui/icons-material/SearchOutlined";
import ChatOutlinedIcon from "@mui/icons-material/ChatOutlined";
import ArticleOutlinedIcon from "@mui/icons-material/ArticleOutlined";
import AppLink from "@/components/Link";
import HomeSlideshow from "@/features/home/components/HomeSlideshow";
import HomeLostAdsSection from "@/features/lost-found/components/HomeLostAdsSection";

const FEATURES = [
  {
    icon: <PetsOutlinedIcon />,
    title: "مدیریت حیوانات خانگی",
    text: "پروفایل کامل برای هر حیوان: عکس، وزن، واکسیناسیون و یادآوری‌ها.",
  },
  {
    icon: <SearchOutlinedIcon />,
    title: "حیوانات گمشده",
    text: "آگهی حیوانات گمشده و پیدا شده را ببینید و به بازگشت آن‌ها به خانه کمک کنید.",
  },
  {
    icon: <ChatOutlinedIcon />,
    title: "مشاوره با متخصصان",
    text: "سؤال‌های خود را درباره سلامت و رفتار حیوان خانگی با متخصصان در میان بگذارید.",
  },
  {
    icon: <ArticleOutlinedIcon />,
    title: "وبلاگ آموزشی",
    text: "مقالات و راهنماهای مراقبت از حیوانات خانگی را بخوانید.",
  },
];

export default function HomePage() {
  return (
    <Container maxWidth="lg" sx={{ py: 4 }}>
      <HomeSlideshow />

      <HomeLostAdsSection />

      <Box sx={{ mt: 6 }}>
        <Typography variant="h5" component="h2" sx={{ fontWeight: 700, mb: 3 }}>
          بنجی چه کاری برای شما انجام می‌دهد؟
        </Typography>
        <Grid container spacing={2}>
          {FEATURES.map((feature) => (
            <Grid key={feature.title} size={{ xs: 12, sm: 6, md: 3 }}>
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
                  {feature.icon}
                </Box>
                <Typography variant="subtitle1" sx={{ fontWeight: 700, mb: 1 }}>
                  {feature.title}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  {feature.text}
                </Typography>
              </Paper>
            </Grid>
          ))}
        </Grid>
      </Box>

      <Box
        sx={{
          mt: 6,
          p: { xs: 3, md: 4 },
          borderRadius: 2,
          bgcolor: "primary.main",
          color: "primary.contrastText",
          textAlign: "center",
        }}
      >
        <Typography variant="h6" sx={{ fontWeight: 700, mb: 1.5 }}>
          همین حالا به بنجی بپیوندید
        </Typography>
        <Typography variant="body2" sx={{ mb: 3, opacity: 0.92 }}>
          ثبت‌نام رایگان است؛ فقط چند ثانیه وقت می‌برد.
        </Typography>
        <Button
          component={AppLink}
          href="/login"
          variant="contained"
          sx={{
            bgcolor: "common.white",
            color: "primary.dark",
            fontWeight: 700,
            px: 5,
            "&:hover": { bgcolor: "grey.100" },
          }}
        >
          ورود / ثبت‌نام
        </Button>
      </Box>
    </Container>
  );
}