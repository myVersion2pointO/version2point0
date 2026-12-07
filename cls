[33mcommit c872b3542cf05d18fa12ebec5967a896764f9f08[m[33m ([m[1;36mHEAD[m[33m -> [m[1;32mmaster[m[33m, [m[1;31morigin/master[m[33m, [m[1;31morigin/HEAD[m[33m)[m
Author: kishan kukunoori <kishankukunoori.dev@gmail.com>
Date:   Mon Dec 7 20:21:53 2026 +0530

    Added debuggin line in Auth controller

[1mdiff --git a/auth_service/src/main/java/com/authService/controller/AuthController.java b/auth_service/src/main/java/com/authService/controller/AuthController.java[m
[1mindex 01f7ee6..1c69d57 100644[m
[1m--- a/auth_service/src/main/java/com/authService/controller/AuthController.java[m
[1m+++ b/auth_service/src/main/java/com/authService/controller/AuthController.java[m
[36m@@ -24,7 +24,7 @@[m [mpublic class AuthController {[m
 [m
     @PostMapping("/login")[m
     public ResponseEntity<?> login(@RequestBody AuthRequest request) {[m
[31m-[m
[32m+[m[32m    System.out.println("enters into the login");[m
         if ("admin".equals(request.getUsername()) &&[m
                 "password".equals(request.getPassword())) {[m
 [m
