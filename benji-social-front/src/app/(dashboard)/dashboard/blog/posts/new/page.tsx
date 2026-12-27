"use client";

import { useRouter } from "next/navigation";
import Typography from "@mui/material/Typography";
import { ROUTES } from "@/config/navigation";
import { useToast } from "@/lib/toast-provider";
import PostForm from "@/features/blog/components/PostForm";
import { useCreateBlogPost } from "@/features/blog/hooks/use-blog-posts";
import { getApiErrorMessage } from "@/features/blog/lib/blog-errors";
import type { CreateBlogPostDto } from "@/features/blog/types/blog.types";

export default function NewBlogPostPage() {
  const router = useRouter();
  const { showToast } = useToast();
  const createPost = useCreateBlogPost();

  const handleSubmit = (values: {
    title: string;
    content: string;
    tags?: string[];
    categories?: string[];
    blogPostStatus: CreateBlogPostDto["blogPostStatus"];
  }) => {
    const dto: CreateBlogPostDto = {
      title: values.title,
      content: values.content,
      tags: values.tags ?? [],
      categories: values.categories ?? [],
      attachmentIds: [],
      blogPostStatus: values.blogPostStatus,
    };
    createPost.mutate(dto, {
      onSuccess: () => {
        showToast("مقاله ساخته شد.", "success");
        router.push(ROUTES.blogAdmin);
      },
      onError: (error) => showToast(getApiErrorMessage(error), "error"),
    });
  };

  return (
    <div>
      <Typography variant="h5" sx={{ fontWeight: 700, mb: 2 }}>
        مقاله جدید
      </Typography>
      <PostForm
        isSubmitting={createPost.isPending}
        onSubmit={handleSubmit}
      />
    </div>
  );
}