import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import request from '../utils/request';

interface UserInfo {
  userId: number;
  username: string;
  nickname: string;
  avatar: string;
  tenantId: number;
}

interface MenuItem {
  id: number;
  menuName: string;
  menuCode: string;
  parentId: number;
  path: string;
  component: string;
  icon: string;
  menuType: number;
  sort: number;
  permission: string;
  children?: MenuItem[];
}

interface UserState {
  token: string | null;
  refreshToken: string | null;
  userInfo: UserInfo | null;
  menuList: MenuItem[];
  permissions: string[];
  setToken: (token: string, refreshToken: string) => void;
  setUserInfo: (info: UserInfo) => void;
  setMenuList: (menus: MenuItem[]) => void;
  setPermissions: (permissions: string[]) => void;
  login: (username: string, password: string) => Promise<void>;
  logout: () => void;
  checkAuth: () => boolean;
}

export const useUserStore = create<UserState>()(
  persist(
    (set, get) => ({
      token: null,
      refreshToken: null,
      userInfo: null,
      menuList: [],
      permissions: [],

      setToken: (token: string, refreshToken: string) => {
        set({ token, refreshToken });
      },

      setUserInfo: (info: UserInfo) => {
        set({ userInfo: info });
      },

      setMenuList: (menus: MenuItem[]) => {
        set({ menuList: menus });
      },

      setPermissions: (permissions: string[]) => {
        set({ permissions });
      },

      login: async (username: string, password: string) => {
        const response = await request.post('/auth/login', {
          username,
          password,
        });

        const { data } = response;
        if (data) {
          set({
            token: data.token,
            refreshToken: data.refreshToken,
            userInfo: {
              userId: data.userId,
              username: data.username,
              nickname: data.nickname,
              avatar: data.avatar,
              tenantId: data.tenantId,
            },
          });

          const menuResponse = await request.get('/system/menu/tree');
          if (menuResponse.data) {
            set({ menuList: menuResponse.data });
          }

          const permResponse = await request.get('/system/menu/permissions');
          if (permResponse.data) {
            set({ permissions: permResponse.data });
          }
        }
      },

      logout: () => {
        set({
          token: null,
          refreshToken: null,
          userInfo: null,
          menuList: [],
          permissions: [],
        });
      },

      checkAuth: () => {
        const { token } = get();
        return !!token;
      },
    }),
    {
      name: 'user-storage',
      partialize: (state) => ({
        token: state.token,
        refreshToken: state.refreshToken,
        userInfo: state.userInfo,
        menuList: state.menuList,
        permissions: state.permissions,
      }),
    }
  )
);
