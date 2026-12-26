1. Route Map
your propose accepted

2. AppBar Position
sticky with elevation={0} and borderBottom

3. Logo Asset
I dont need dark mode. my logo is svg black and white minimal with white background


4. Auth Status Resolution
Save and Read tokens from localStorage; if present, assume authenticated. On expiry, use POST /api/auth/otp/refresh.
my refresh token path is 

  'http://localhost:8080/api/auth/otp/refresh' 


 5.Notifications Endpoint is 
  @Tag(name = "Notifications", description = "Lists the authenticated user’s unread or paginated notifications and marks an owned notification as read.")
@RestController
@RequestMapping("/api/v1/notifications")

6. Theme Mode
only light mode must generate.

7. Route Groups
 route groups instead of a client-side usePathname check in the root layout.

8. Project Structure (src/ directory)
generate /scr directory and use best practices


9. Dashboard Auth Guard
 For /dashboard/* routes, is there a route-level auth guard (redirect to /login if anonymous)

10. Logo Size in AppBar
 40*40

11. Drawer Anchor in RTL
 mobile Drawer should open from the physical right in RTL

 12. Notifications Bell on Mobile
notifications bell remain visible in the AppBar on mobile

13. Skip Link
add a "Skip to content" (پرش به محتوا) link for accessibility

14. partialPrefetching Flag
remove it

15. cacheComponents: true in Next 16
navbar as a client component is acceptable,also  layouts must not perform blocking sync IO/prerender

16. Providers Order
confirmed your Order

17. Auth Feature Scope
Confirm the minimal auth feature to create under. Also deploy refresh token to avoid many times login

18. Logout Behavior
use POST /api/auth/otp/logout/all  + clear local tokens + set state anonymous + invalidate queries + router.push('/').

19. Profile Data Source
the avatar/name in the user menu come from GET /api/users/profile/me via a useProfile hook

20. RTL Cache Setup
I confirm your choice

21. Design Decisions Still Open
Primary color is default mui theme. white and blue. font must be varizi. no text after logo needed.

22. Implementation Scope
please develop also the prerequisite infrastructure (theme, axios, auth feature, providers, route groups) in the same task

23. Current State of the Repo
if any file out of scope exists, remove it and change anything you need.


24. Logo File Name After SVG Conversion
in public folder I put logo.svg

25. Favicon
sure I nned a favicon.generate a simplified favicon from the logo,


26. Persian Text Direction in Navbar
all labels are Persian and the navbar is fully RTL

27. Testing / Verification
no test needed,agent should perform manual verification

28. Dependency Approval
I am okay with the agent installing any missing dependencies needed for the navbar

29. Backend Availability
backend is running in http://localhost:8080/

30. Lint / Typecheck Scope
sure, you must run and fix errors

31. File Naming Convention
Confirm the naming style for components:
PascalCase for component files (AppNavbar.tsx)
kebab-case for hooks (use-auth.ts)
kebab-case for services (auth.service.ts)


32. Error Boundary / Fallback
 If useAuth() throws or the auth provider fails to load,navbar must render anonymous state

 33. Mobile Drawer width: use your recommendation (min(80vw, 320px))

 34. Active Link Styling
color: primary.main + fontWeight: 700

35. Logo + Brand Name
 the navbar show only the logo image

 