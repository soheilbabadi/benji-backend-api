"use client";

import { useCallback, useEffect, useRef, useState } from "react";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import IconButton from "@mui/material/IconButton";
import Typography from "@mui/material/Typography";
import useMediaQuery from "@mui/material/useMediaQuery";
import { useTheme } from "@mui/material/styles";
import ArrowBackIosIcon from "@mui/icons-material/ArrowBackIos";
import ArrowForwardIosIcon from "@mui/icons-material/ArrowForwardIos";
import useEmblaCarousel from "embla-carousel-react";
import AppLink from "@/components/Link";

/** One slideshow slide: gradient background, copy, and a call to action. */
interface Slide {
  /** CSS gradient used as the slide backdrop until real photos are added. */
  gradient: string;
  title: string;
  subtitle: string;
  ctaLabel: string;
  ctaHref: string;
}

const SLIDES: Slide[] = [
  {
    gradient: "linear-gradient(135deg, #1e3a5f 0%, #2d6a8f 55%, #4a9db8 100%)",
    title: "بنجی، همراه حیوان خانگی شما",
    subtitle:
      "پروفایل کامل برای حیوان خانگی‌تان بسازید، یادآوری‌ها و مراقبت‌ها را مدیریت کنید و از همه‌چیز آگاه باشید.",
    ctaLabel: "شروع کنید",
    ctaHref: "/login",
  },
  {
    gradient: "linear-gradient(135deg, #5b3a70 0%, #8f5a9e 55%, #c48fc4 100%)",
    title: "حیوان گمشده را اینجا پیدا کنید",
    subtitle:
      "آگهی‌های حیوانات گمشده و پیدا شده را ببینید و به پیدا شدن دوست جانوری خود کمک کنید.",
    ctaLabel: "حیوانات گمشده",
    ctaHref: "/lost-found",
  },
  {
    gradient: "linear-gradient(135deg, #704a2a 0%, #a9713d 55%, #d9a566 100%)",
    title: "با متخصصان مشاوره بگیرید",
    subtitle:
      "سؤال‌های خود درباره تغذیه، سلامت و رفتار حیوان خانگی را با متخصصان در میان بگذارید.",
    ctaLabel: "مشاوره بگیرید",
    ctaHref: "/login",
  },
];

/** Auto-advance interval in milliseconds. */
const AUTO_PLAY_MS = 6000;

export default function HomeSlideshow() {
  const theme = useTheme();
  const isDesktop = useMediaQuery(theme.breakpoints.up("md"));
  const [emblaRef, emblaApi] = useEmblaCarousel({
    loop: true,
    align: "start",
    // The site is RTL; embla reverses scroll direction so slides move
    // right-to-left and arrows read correctly.
    direction: "rtl",
    duration: 25,
  });
  const [selectedIndex, setSelectedIndex] = useState(0);
  const [autoPlay, setAutoPlay] = useState(true);
  const autoPlayRef = useRef(autoPlay);
  autoPlayRef.current = autoPlay;

  const scrollTo = useCallback(
    (index: number) => {
      emblaApi?.scrollTo(index);
    },
    [emblaApi],
  );

  const scrollPrev = useCallback(() => {
    emblaApi?.scrollPrev();
  }, [emblaApi]);

  const scrollNext = useCallback(() => {
    emblaApi?.scrollNext();
  }, [emblaApi]);

  useEffect(() => {
    if (!emblaApi) {
      return;
    }
    const onSelect = () => setSelectedIndex(emblaApi.selectedScrollSnap());
    emblaApi.on("select", onSelect);
    return () => {
      emblaApi.off("select", onSelect);
    };
  }, [emblaApi]);

  // Auto-advance; paused while hovering, focused, or when the user has
  // interacted with the controls (autoPlay flipped off).
  useEffect(() => {
    if (!emblaApi || !autoPlay || !isDesktop) {
      return;
    }
    const timer = window.setInterval(() => {
      if (autoPlayRef.current) {
        emblaApi.scrollNext();
      }
    }, AUTO_PLAY_MS);
    return () => window.clearInterval(timer);
  }, [emblaApi, autoPlay, isDesktop]);

  const pause = useCallback(() => setAutoPlay(false), []);
  const resume = useCallback(() => setAutoPlay(true), []);

  return (
    <Box
      sx={{ position: "relative", overflow: "hidden", borderRadius: 2 }}
      onMouseEnter={pause}
      onMouseLeave={resume}
      onFocus={pause}
      onBlur={resume}
    >
      <Box ref={emblaRef} sx={{ overflow: "hidden" }}>
        <Box sx={{ display: "flex" }}>
          {SLIDES.map((slide) => (
            <Box
              key={slide.title}
              sx={{
                flex: "0 0 100%",
                minWidth: 0,
                background: slide.gradient,
                color: "common.white",
                px: { xs: 3, md: 6 },
                py: { xs: 5, md: 8 },
                display: "flex",
                flexDirection: "column",
                justifyContent: "center",
                alignItems: "flex-start",
                minHeight: { xs: 280, md: 380 },
              }}
            >
              <Typography
                variant="h4"
                component="h2"
                sx={{ fontWeight: 700, mb: 1.5, maxWidth: 560 }}
              >
                {slide.title}
              </Typography>
              <Typography
                variant="body1"
                sx={{ mb: 3, maxWidth: 520, opacity: 0.92, lineHeight: 1.9 }}
              >
                {slide.subtitle}
              </Typography>
              <Button
                component={AppLink}
                href={slide.ctaHref}
                variant="contained"
                sx={{
                  bgcolor: "common.white",
                  color: "primary.dark",
                  fontWeight: 700,
                  px: 4,
                  "&:hover": { bgcolor: "grey.100" },
                }}
              >
                {slide.ctaLabel}
              </Button>
            </Box>
          ))}
        </Box>
      </Box>

      {/* Arrows */}
      <IconButton
        onClick={scrollPrev}
        aria-label="اسلاید قبلی"
        sx={{
          position: "absolute",
          top: "50%",
          left: { xs: 4, md: 12 },
          transform: "translateY(-50%)",
          bgcolor: "rgba(255,255,255,0.2)",
          color: "common.white",
          "&:hover": { bgcolor: "rgba(255,255,255,0.35)" },
        }}
      >
        <ArrowForwardIosIcon fontSize="small" />
      </IconButton>
      <IconButton
        onClick={scrollNext}
        aria-label="اسلاید بعدی"
        sx={{
          position: "absolute",
          top: "50%",
          right: { xs: 4, md: 12 },
          transform: "translateY(-50%)",
          bgcolor: "rgba(255,255,255,0.2)",
          color: "common.white",
          "&:hover": { bgcolor: "rgba(255,255,255,0.35)" },
        }}
      >
        <ArrowBackIosIcon fontSize="small" />
      </IconButton>

      {/* Dots */}
      <Box
        sx={{
          position: "absolute",
          bottom: 12,
          left: 0,
          right: 0,
          display: "flex",
          justifyContent: "center",
          gap: 1,
        }}
      >
        {SLIDES.map((slide, index) => (
          <Box
            key={slide.title}
            component="button"
            aria-label={`اسلاید ${index + 1}`}
            aria-current={index === selectedIndex}
            onClick={() => scrollTo(index)}
            sx={{
              width: index === selectedIndex ? 24 : 8,
              height: 8,
              borderRadius: 4,
              border: "none",
              cursor: "pointer",
              bgcolor: index === selectedIndex ? "common.white" : "rgba(255,255,255,0.45)",
              transition: "all 0.25s ease",
              p: 0,
            }}
          />
        ))}
      </Box>
    </Box>
  );
}